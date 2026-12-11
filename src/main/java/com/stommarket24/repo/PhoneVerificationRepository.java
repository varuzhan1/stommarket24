package com.stommarket24.repo;

import com.stommarket24.domain.PhoneVerification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PhoneVerificationRepository extends JpaRepository<PhoneVerification, Long> {
    Optional<PhoneVerification> findFirstByUserIdOrderByIdDesc(Long userId);
    void deleteByUserId(Long userId);
    long countByUserIdAndCreatedAtAfter(Long userId, LocalDateTime after);

    /** The latest unused code, locked, so parallel guesses can't skip the attempt counter. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from PhoneVerification v where v.id = (select max(x.id) from PhoneVerification x where x.userId = :userId)")
    Optional<PhoneVerification> lockLatest(@Param("userId") Long userId);
}
