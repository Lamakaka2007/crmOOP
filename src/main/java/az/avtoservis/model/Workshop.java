package az.avtoservis.model;

import jakarta.persistence.*;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** Avtoservis. Bütün digər məlumatlar bir servisə bağlıdır. */
@Entity
public class Workshop implements MapPlace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private String address;
    private String phone;

    @Embedded
    private Location location;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> brands = new TreeSet<>();

    protected Workshop() {
    }

    public Workshop(String name, String address, String phone, Location location, Collection<String> brands) {
        this.name = Text.required(name, "Servisin adı");
        this.address = Text.required(address, "Ünvan");
        this.phone = PhoneNumber.normalize(phone);
        this.location = location;
        this.brands.addAll(brands);
    }

    public Long getId() { return id; }
    @Override
    public String getName() { return name; }
    @Override
    public String getAddress() { return address; }
    @Override
    public String getPhone() { return phone; }
    @Override
    public Location getLocation() { return location; }
    @Override
    public Set<String> getBrands() { return Collections.unmodifiableSet(new TreeSet<>(brands)); }
}
