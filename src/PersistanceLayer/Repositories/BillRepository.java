package PersistanceLayer.Repositories;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Models.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillRepository extends JpaRepository<Bill, UUID> {
    Optional<Bill> findByTableIdAndStatus(UUID tableId, BillStatus status);

    List<Bill> findByStatusOrderByOpenTimeDesc(BillStatus status);
}
