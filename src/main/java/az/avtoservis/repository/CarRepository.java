package az.avtoservis.repository;

import az.avtoservis.model.Car;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByIdAndWorkshopId(Long id, Long workshopId);

    Optional<Car> findByWorkshopIdAndPlate(Long workshopId, String plate);

    /** Nömrə (tiresiz də olar), ad və ya telefon üzrə axtarış. */
    @Query("""
            select c from Car c join fetch c.customer cu
            where c.workshop.id = :workshopId
              and (lower(cu.name) like lower(concat('%', :text, '%'))
                or (:plain <> '' and replace(c.plate, '-', '') like concat('%', :plain, '%'))
                or (:plain <> '' and replace(cu.phone, '-', '') like concat('%', :plain, '%')))
            order by c.id desc""")
    List<Car> search(Long workshopId, String text, String plain, Limit limit);
}
