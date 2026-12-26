package az.avtoservis.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** İş haqqı: sabit qiymət. */
@Entity
@DiscriminatorValue("SERVICE")
public class ServiceItem extends OrderItem {
    @Column(precision = 12, scale = 2)
    private BigDecimal fee;

    protected ServiceItem() {
    }

    public ServiceItem(String name, BigDecimal fee) {
        super(name);
        this.fee = Money.positive(fee, "Qiymət");
    }

    @Override
    public BigDecimal getPrice() { return fee; }
}
