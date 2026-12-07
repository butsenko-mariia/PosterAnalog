package PersistanceLayer.Repositories;

import PersistanceLayer.Models.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TableRepository extends JpaRepository<RestaurantTable, UUID> {
}
