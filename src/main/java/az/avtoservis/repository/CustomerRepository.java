package az.avtoservis.repository;

import az.avtoservis.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findFirstByWorkshopIdAndPhone(Long workshopId, String phone);
}
