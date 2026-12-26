package az.avtoservis.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"workshop_id", "plate"}))
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String plate;
    @Column(nullable = false)
    private String brand;
    @Column(nullable = false)
    private String model;
    private int mileage;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Workshop workshop;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Customer customer;

    @OneToMany(mappedBy = "car")
    @OrderBy("id desc")
    private List<RepairOrder> history = new ArrayList<>();

    protected Car() {
    }

    public Car(Customer customer, String plate, String brand, String model, int mileage) {
        this.workshop = customer.getWorkshop();
        this.customer = customer;
        this.plate = normalizePlate(plate);
        this.brand = Text.required(brand, "Marka");
        this.model = Text.required(model, "Model");
        updateMileage(mileage);
        customer.addCar(this);
    }

    /** "10aa001", "10 AA 001" və "10-AA-001" eyni maşındır. */
    public static String normalizePlate(String raw) {
        String plain = raw == null ? "" : raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        if (plain.length() < 4 || plain.length() > 10) {
            throw new RuleException("Dövlət nömrəsi yanlışdır. Nümunə: 10-AA-001");
        }
        return plain.replaceFirst("^(\\d{2})([A-Z]{2})(\\d{3})$", "$1-$2-$3");
    }

    public void updateMileage(int value) {
        if (value < mileage) {
            throw new RuleException("Yürüş azala bilməz. Son qeyd: " + mileage + " km");
        }
        if (value > 3_000_000) {
            throw new RuleException("Yürüş yanlışdır");
        }
        mileage = value;
    }

    void addOrder(RepairOrder order) { // yalnız RepairOrder konstruktoru çağırır
        history.addFirst(order);
    }

    public Long getId() { return id; }
    public String getPlate() { return plate; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getMileage() { return mileage; }
    public Customer getCustomer() { return customer; }
    public Workshop getWorkshop() { return workshop; }
    public List<RepairOrder> getHistory() { return List.copyOf(history); }
    public String getInfo() { return brand + " " + model + " (" + plate + ")"; }
}
