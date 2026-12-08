package PersistanceLayer.Repositories;

import PersistanceLayer.Models.Supply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupplyRepository extends JpaRepository<Supply, UUID> {
    List<Supply> findAllByOrderByDateTimeDesc();
}
