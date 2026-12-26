package az.avtoservis.repository;

import az.avtoservis.model.Employee;
import az.avtoservis.model.Mechanic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query("select e from Employee e join fetch e.workshop where e.username = :username")
    Optional<Employee> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Employee> findByWorkshopIdOrderByName(Long workshopId);

    @Query("select m from Mechanic m where m.workshop.id = :workshopId order by m.name")
    List<Mechanic> findMechanics(Long workshopId);

    @Query("select m from Mechanic m where m.id = :id and m.workshop.id = :workshopId")
    Optional<Mechanic> findMechanic(Long id, Long workshopId);
}
