package com.stommarket24.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Local mode: the SMS goes to the log and the code is returned by the API so the UI can show it. */
@Component
@ConditionalOnProperty(name = "app.sms.provider", havingValue = "log", matchIfMissing = true)
public class LogSmsSender implements SmsSender {
    private static final Logger log = LoggerFactory.getLogger(LogSmsSender.class);

    @Override public boolean exposesCodes() { return true; }

    @Override public void send(String phone, String text) {
        String masked = phone.length() > 4 ? "*".repeat(phone.length() - 4) + phone.substring(phone.length() - 4) : phone;
        log.info("SMS (local mode, not sent) to {}: {}", masked, text);
    }
}
