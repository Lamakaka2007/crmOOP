package az.avtoservis.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer extends Person {
    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<Car> cars = new ArrayList<>();

    protected Customer() {
    }

    public Customer(Workshop workshop, String name, String phone) {
        super(workshop, name, phone);
    }

    void addCar(Car car) { // yalnız Car konstruktoru çağırır
        cars.add(car);
    }

    public List<Car> getCars() { return List.copyOf(cars); }

    @Override
    public String getRole() { return "Müştəri"; }
}
