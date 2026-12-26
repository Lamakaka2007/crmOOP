package az.avtoservis.service;

import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Sınaq SMS: yalnız ekrana yazır. Real göndərmə üçün provayder lazımdır. */
@Component
@ConditionalOnProperty(name = "app.notification", havingValue = "sms")
public class SmsSender implements NotificationSender {
    @Override
    public Delivery send(String phone, String text) {
        LoggerFactory.getLogger(SmsSender.class).info("[SINAQ SMS] {}: {}", phone, text);
        return new Delivery("Sınaq SMS ekrana yazıldı, real mesaj getmədi", null);
    }
}
