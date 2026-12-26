package az.avtoservis.repository;

import az.avtoservis.model.Part;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartRepository extends JpaRepository<Part, Long> {
    List<Part> findByWorkshopIdOrderByName(Long workshopId);

    Optional<Part> findByIdAndWorkshopId(Long id, Long workshopId);
}
