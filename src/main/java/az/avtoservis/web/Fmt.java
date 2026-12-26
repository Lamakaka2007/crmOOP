package az.avtoservis.web;

import az.avtoservis.model.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Səhifələrdə pul və tarixin eyni görünməsi üçün: @fmt.money(...). */
@Component("fmt")
public class Fmt {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM");

    public String money(BigDecimal amount) { return Money.format(amount); }

    public String time(LocalDateTime value) {
        return value == null ? "" : TIME.format(value);
    }

    public String day(LocalDate value) {
        return DAY.format(value);
    }

    /** Sütunun hündürlüyü, faizlə. */
    public String percent(BigDecimal value, BigDecimal max) {
        if (max.signum() == 0) {
            return "0";
        }
        return value.multiply(BigDecimal.valueOf(100)).divide(max, 1, RoundingMode.HALF_UP).toPlainString();
    }
}
