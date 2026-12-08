package PersistanceLayer.Repositories;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Models.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillRepository extends JpaRepository<Bill, UUID> {
    Optional<Bill> findByTableIdAndStatus(UUID tableId, BillStatus status);

    List<Bill> findByStatusOrderByOpenTimeDesc(BillStatus status);

    List<Bill> findByStatusAndCloseTimeBetween(BillStatus status, LocalDateTime from, LocalDateTime to);

    List<Bill> findByShiftId(UUID shiftId);

    List<Bill> findByClientIdAndStatus(UUID clientId, BillStatus status);

    boolean existsByStatus(BillStatus status);
}
