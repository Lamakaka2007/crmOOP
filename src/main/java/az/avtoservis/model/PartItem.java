package az.avtoservis.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** İşlədilən hissə: qiymət x say. Qiymət yadda saxlanır, sonra anbarda dəyişsə köhnə hesab dəyişmir. */
@Entity
@DiscriminatorValue("PART")
public class PartItem extends OrderItem {
    @ManyToOne(fetch = FetchType.LAZY)
    private Part part;
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(precision = 12, scale = 2)
    private BigDecimal unitCost;
    private Integer quantity;

    protected PartItem() {
    }

    public PartItem(Part part, int quantity) {
        super(part.getName());
        if (quantity <= 0) {
            throw new RuleException("Say sıfırdan böyük olmalıdır");
        }
        if (quantity > part.getStock()) {
            throw new RuleException("Anbarda kifayət qədər yoxdur: " + part.getName()
                    + ", qalıq " + part.getStock());
        }
        this.part = part;
        this.unitPrice = part.getSalePrice();
        this.unitCost = part.getPurchasePrice();
        this.quantity = quantity;
    }

    @Override
    public BigDecimal getPrice() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    /** Satış və alış qiyməti arasındakı fərq. */
    public BigDecimal getMargin() {
        return unitPrice.subtract(unitCost).multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean isFromStock() { return true; }

    @Override
    protected void onApproved() { part.reduceStock(quantity); }

    @Override
    protected void onReleased() { part.addStock(quantity); }

    public Part getPart() { return part; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
