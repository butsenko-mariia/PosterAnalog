package PersistanceLayer.Repositories;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Models.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    // Черга для екрана кухні/бару: активні замовлення відкритих чеків
    List<Order> findByDestinationAndStatusInAndBillStatusOrderByDateTimeAsc(
            Destination destination, Collection<OrderStatus> statuses, BillStatus billStatus);

    List<Order> findByBillIdOrderByDateTimeAsc(UUID billId);
}
