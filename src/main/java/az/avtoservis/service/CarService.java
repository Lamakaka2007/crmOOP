package az.avtoservis.service;

import az.avtoservis.model.*;
import az.avtoservis.repository.*;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Müştərilər və avtomobillər. */
@Service
@Transactional
public class CarService {
    private final CarRepository cars;
    private final CustomerRepository customers;
    private final WorkshopRepository workshops;

    public CarService(CarRepository cars, CustomerRepository customers, WorkshopRepository workshops) {
        this.cars = cars;
        this.customers = customers;
        this.workshops = workshops;
    }

    @Transactional(readOnly = true)
    public List<Car> search(CurrentUser user, String query) {
        String text = query == null ? "" : query.strip();
        String plain = text.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        return cars.search(user.workshopId(), text, plain, Limit.of(50));
    }

    @Transactional(readOnly = true)
    public Optional<Car> findByPlate(CurrentUser user, String plate) {
        return cars.findByWorkshopIdAndPlate(user.workshopId(), Car.normalizePlate(plate));
    }

    @Transactional(readOnly = true)
    public Car get(CurrentUser user, Long id) {
        return cars.findByIdAndWorkshopId(id, user.workshopId()).orElseThrow(NotFoundException::new);
    }

    /** Telefon artıq varsa, maşın həmin müştəriyə bağlanır: müştəri iki dəfə yazılmır. */
    public Car register(CurrentUser user, String customerName, String phone,
                        String plate, String brand, String model, int mileage) {
        if (findByPlate(user, plate).isPresent()) {
            throw new RuleException("Bu nömrəli maşın artıq qeydiyyatdadır");
        }
        Customer customer = customers
                .findFirstByWorkshopIdAndPhone(user.workshopId(), PhoneNumber.normalize(phone))
                .orElseGet(() -> new Customer(workshops.getReferenceById(user.workshopId()), customerName, phone));
        Car car = new Car(customer, plate, brand, model, mileage);
        customers.save(customer);
        return cars.save(car);
    }
}
