package com.stommarket24.service;

import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.PhoneVerification;
import com.stommarket24.domain.UserStatus;
import com.stommarket24.repo.AppUserRepository;
import com.stommarket24.repo.PhoneVerificationRepository;
import com.stommarket24.sms.SmsSender;
import com.stommarket24.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phone confirmation by a 6-digit SMS code: NEW -> VERIFIED.
 *
 * <p>Protection: only a SHA-256 hash of the code is stored; a code lives 10 minutes; 5 wrong attempts
 * burn it; a new code at most once a minute and 5 per hour; the code row is locked while it is checked,
 * so parallel guesses can't bypass the counter; comparison is constant-time. A number already confirmed by
 * another account can't be confirmed again.
 */
@Service
public class PhoneVerificationService {
    static final Duration TTL = Duration.ofMinutes(10);
    static final Duration RESEND = Duration.ofSeconds(60);
    static final int MAX_ATTEMPTS = 5;
    static final int MAX_PER_HOUR = 5;
    private static final SecureRandom RND = new SecureRandom();

    private final PhoneVerificationRepository codes;
    private final AppUserRepository users;
    private final SmsSender sms;

    public PhoneVerificationService(PhoneVerificationRepository codes, AppUserRepository users, SmsSender sms) {
        this.codes = codes; this.users = users; this.sms = sms;
    }

    /** "+374 (91) 12-34-56" -> "+37491123456"; null if it doesn't look like a phone number. */
    public static String normalize(String phone) {
        if (phone == null) return null;
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 8 || digits.length() > 15) return null;
        if (!phone.strip().matches("^[+\\d][\\d\\s()-]*$")) return null;
        return "+" + digits;
    }

    @Transactional
    public Map<String, Object> send(AppUser who, String rawPhone) {
        String phone = normalize(rawPhone);
        if (phone == null) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", Map.of("phone", "invalid")));
        AppUser u = users.lockById(who.getId()).orElseThrow();
        if (u.isVerified() && phone.equals(u.getPhone())) throw new ApiException(HttpStatus.CONFLICT, "already_verified");
        if (users.existsByPhoneAndStatusAndIdNot(phone, UserStatus.VERIFIED, u.getId())) throw new ApiException(HttpStatus.CONFLICT, "phone_taken");
        LocalDateTime now = LocalDateTime.now();
        var last = codes.findFirstByUserIdOrderByIdDesc(u.getId());
        if (last.isPresent() && last.get().getCreatedAt().plus(RESEND).isAfter(now)) {
            long wait = Duration.between(now, last.get().getCreatedAt().plus(RESEND)).toSeconds() + 1;
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, Map.of("error", "resend_too_soon", "retry_after", wait));
        }
        if (codes.countByUserIdAndCreatedAtAfter(u.getId(), now.minusHours(1)) >= MAX_PER_HOUR) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, Map.of("error", "too_many_codes", "retry_after", 3600));
        }
        String code = String.format("%06d", RND.nextInt(1_000_000));
        codes.save(new PhoneVerification(u.getId(), phone, hash(code), now.plus(TTL)));
        sms.send(phone, "stommarket24: " + code);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("phone", phone);
        res.put("expires_in", TTL.toSeconds());
        res.put("resend_in", RESEND.toSeconds());
        if (sms.exposesCodes()) res.put("dev_code", code);
        return res;
    }

    /** Wrong attempts are counted even though the call ends with an error, hence noRollbackFor. */
    @Transactional(noRollbackFor = ApiException.class)
    public AppUser verify(AppUser who, String code) {
        PhoneVerification v = codes.lockLatest(who.getId()).orElse(null);
        if (v == null || v.getConsumedAt() != null) throw new ApiException(HttpStatus.BAD_REQUEST, "no_active_code");
        if (v.getExpiresAt().isBefore(LocalDateTime.now())) throw new ApiException(HttpStatus.GONE, "code_expired");
        if (v.getAttempts() >= MAX_ATTEMPTS) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "too_many_attempts");
        String c = code == null ? "" : code.strip();
        if (!c.matches("\\d{6}") || !MessageDigest.isEqual(hash(c).getBytes(StandardCharsets.US_ASCII), v.getCodeHash().getBytes(StandardCharsets.US_ASCII))) {
            v.failedAttempt();
            int left = MAX_ATTEMPTS - v.getAttempts();
            if (left <= 0) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "too_many_attempts");
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "invalid_code", "attempts_left", left));
        }
        AppUser u = users.lockById(who.getId()).orElseThrow();
        if (users.existsByPhoneAndStatusAndIdNot(v.getPhone(), UserStatus.VERIFIED, u.getId())) throw new ApiException(HttpStatus.CONFLICT, "phone_taken");
        v.consume();
        u.verifyPhone(v.getPhone());
        return u;
    }

    static String hash(String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(code.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
