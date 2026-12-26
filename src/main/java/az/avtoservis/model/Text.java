package az.avtoservis.model;

/** Mətn sahələri üçün ortaq yoxlama. */
public final class Text {
    private static final int MAX_LENGTH = 200;

    private Text() {
    }

    public static String required(String value, String field) {
        String text = optional(value, field);
        if (text.isEmpty()) {
            throw new RuleException(field + " yazılmayıb");
        }
        return text;
    }

    public static String optional(String value, String field) {
        String text = value == null ? "" : value.strip();
        if (text.length() > MAX_LENGTH) {
            throw new RuleException(field + " çox uzundur");
        }
        return text;
    }
}
