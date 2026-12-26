package az.avtoservis.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ödəniş qeydi. Real bank əməliyyatı deyil. */
@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private RepairOrder repairOrder;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private LocalDateTime paidAt;

    protected Payment() {
    }

    Payment(RepairOrder repairOrder, BigDecimal amount, LocalDateTime paidAt) {
        this.repairOrder = repairOrder;
        this.amount = Money.positive(amount, "Məbləğ");
        this.paidAt = paidAt;
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
