package az.avtoservis.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Pul üçün ortaq yoxlamalar. double yox, BigDecimal: qəpiklər itmir. */
public final class Money {
    private static final BigDecimal MAX = new BigDecimal("1000000");

    private Money() {
    }

    /** 30 → "30 AZN", 12.5 → "12.50 AZN". */
    public static String format(BigDecimal amount) {
        BigDecimal value = amount.setScale(2, RoundingMode.HALF_UP);
        boolean whole = value.stripTrailingZeros().scale() <= 0;
        return String.format(Locale.ROOT, whole ? "%,.0f" : "%,.2f", value).replace(",", " ") + " AZN";
    }

    /** Sıfırdan böyük məbləğ tələb edir. */
    public static BigDecimal positive(BigDecimal amount, String field) {
        BigDecimal value = notNegative(amount, field);
        if (value.signum() == 0) {
            throw new RuleException(field + " sıfırdan böyük olmalıdır");
        }
        return value;
    }

    /** Sıfır və ya daha böyük məbləğ tələb edir. */
    public static BigDecimal notNegative(BigDecimal amount, String field) {
        if (amount == null) {
            throw new RuleException(field + " yazılmayıb");
        }
        if (amount.signum() < 0 || amount.compareTo(MAX) > 0) {
            throw new RuleException(field + " yanlışdır");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
