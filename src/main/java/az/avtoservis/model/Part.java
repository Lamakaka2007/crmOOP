package az.avtoservis.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Anbardakı ehtiyat hissəsi. */
@Entity
public class Part {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Workshop workshop;

    @Column(nullable = false)
    private String name;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salePrice;
    private int stock; // private: yalnız addStock və reduceStock dəyişə bilir
    private int minStock;

    /** İki nəfər eyni anda son hissəni götürsə, ikincisi xəta alır. */
    @Version
    private long version;

    protected Part() {
    }

    public Part(Workshop workshop, String name, BigDecimal purchasePrice, BigDecimal salePrice,
                int stock, int minStock) {
        if (stock < 0 || minStock < 0) {
            throw new RuleException("Say mənfi ola bilməz");
        }
        this.workshop = workshop;
        this.name = Text.required(name, "Hissənin adı");
        this.purchasePrice = Money.notNegative(purchasePrice, "Alış qiyməti");
        this.salePrice = Money.positive(salePrice, "Satış qiyməti");
        this.stock = stock;
        this.minStock = minStock;
    }

    public void reduceStock(int count) {
        if (count <= 0) {
            throw new RuleException("Say sıfırdan böyük olmalıdır");
        }
        if (count > stock) {
            throw new RuleException("Anbarda kifayət qədər yoxdur: " + name + ", qalıq " + stock);
        }
        stock -= count;
    }

    public void addStock(int count) {
        if (count <= 0 || count > 100_000) {
            throw new RuleException("Say yanlışdır");
        }
        stock += count;
    }

    public boolean isLow() { return stock <= minStock; }

    public Long getId() { return id; }
    public Workshop getWorkshop() { return workshop; }
    public String getName() { return name; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public BigDecimal getSalePrice() { return salePrice; }
    public int getStock() { return stock; }
    public int getMinStock() { return minStock; }
}
