package PersistanceLayer.Repositories;

import PersistanceLayer.Models.OrderItem;
import PersistanceLayer.Models.OrderItemId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, OrderItemId> {
}
