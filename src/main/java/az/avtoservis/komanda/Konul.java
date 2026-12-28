package az.avtoservis.komanda;

import az.avtoservis.service.NotificationSender;
import az.avtoservis.service.SmsSender;
import az.avtoservis.service.WhatsAppLinkSender;

/**
 * Könül: INTERFACE.
 * NotificationSender müqavilədir: "mesaj göndərməyi bacar". Necə göndərməyi hər class özü bilir.
 */
public class Konul {
    public static void main(String[] args) {
        System.out.println("1) WhatsApp ilə:");
        notifyCustomer(new WhatsAppLinkSender());

        System.out.println("\n2) SMS ilə (sınaq, real mesaj getmir):");
        notifyCustomer(new SmsSender());
    }

    /** Bu metod interface ilə işləyir: WhatsApp, yoxsa SMS olduğunu bilmir. */
    private static void notifyCustomer(NotificationSender sender) {
        NotificationSender.Delivery result = sender.send("050-000-00-10", "Maşınınız hazırdır");
        System.out.println("   Nəticə: " + result.info());
        if (result.link() != null) {
            System.out.println("   Link: " + result.link());
        }
    }
}
