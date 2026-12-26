package az.avtoservis.service;

import az.avtoservis.model.PhoneNumber;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/** WhatsApp-ı hazır mətnlə açır. Mesajı işçi özü göndərir: pulsuzdur, müqavilə lazım deyil. */
@Component
@ConditionalOnProperty(name = "app.notification", havingValue = "whatsapp", matchIfMissing = true)
public class WhatsAppLinkSender implements NotificationSender {
    @Override
    public Delivery send(String phone, String text) {
        String link = UriComponentsBuilder.fromUriString("https://wa.me/{phone}?text={text}")
                .encode()
                .buildAndExpand(Map.of("phone", PhoneNumber.international(phone), "text", text))
                .toUriString();
        return new Delivery("WhatsApp açıldı", link);
    }
}
