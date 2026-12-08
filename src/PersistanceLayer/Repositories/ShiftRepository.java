package PersistanceLayer.Repositories;

import PersistanceLayer.Enums.ShiftStatus;
import PersistanceLayer.Models.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftRepository extends JpaRepository<Shift, UUID> {
    Optional<Shift> findFirstByStatus(ShiftStatus status);

    List<Shift> findAllByOrderByOpenTimeDesc();
}
