package PersistanceLayer.Repositories;

import PersistanceLayer.Models.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    List<Inventory> findAllByOrderByDateTimeDesc();
}
