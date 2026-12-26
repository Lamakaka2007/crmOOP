package az.avtoservis.model;

/** Azərbaycan nömrələrini bir formata salır: 050-123-45-67. */
public final class PhoneNumber {
    private PhoneNumber() {
    }

    public static String normalize(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.startsWith("994")) {
            digits = digits.substring(3);
        } else if (digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        if (digits.length() != 9) {
            throw new RuleException("Telefon nömrəsi yanlışdır. Nümunə: 050-123-45-67");
        }
        return "0" + digits.substring(0, 2) + "-" + digits.substring(2, 5)
                + "-" + digits.substring(5, 7) + "-" + digits.substring(7);
    }

    /** WhatsApp üçün beynəlxalq format: 994501234567. */
    public static String international(String phone) {
        return "994" + normalize(phone).replace("-", "").substring(1);
    }
}
