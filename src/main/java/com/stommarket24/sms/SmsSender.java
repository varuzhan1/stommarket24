package com.stommarket24.sms;

/**
 * Sends a text message. The default {@link LogSmsSender} only writes it to the log (local development,
 * no paid services). A real provider is another implementation of this interface plus
 * {@code app.sms.provider=<id>}; nothing else in the code changes.
 */
public interface SmsSender {
    /** true when the code is not really delivered and the API may show it to the user (local mode). */
    boolean exposesCodes();
    void send(String phone, String text);
}
