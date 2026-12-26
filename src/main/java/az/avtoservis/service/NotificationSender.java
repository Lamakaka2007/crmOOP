package az.avtoservis.service;

/** Abstraction: sistem sadəcə "göndər" deyir, necə göndərildiyini bilmir. */
public interface NotificationSender {
    /**
     * @param info işçiyə göstərilən nəticə
     * @param link açılmalı səhifə, yoxdursa null
     */
    record Delivery(String info, String link) {
    }

    Delivery send(String phone, String text);
}
