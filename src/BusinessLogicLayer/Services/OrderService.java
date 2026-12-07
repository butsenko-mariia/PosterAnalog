package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Models.*;
import PersistanceLayer.Repositories.*;
import PresantationLayer.DTO.OrderDTO;
import PresantationLayer.DTO.Requests.CreateOrderRequest;
import PresantationLayer.DTO.Requests.OrderLineRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final BillRepository bills;
    private final MenuItemRepository menuItems;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;

    // Кнопка "Відправити на кухню/бар": позиції групуються за призначенням категорії,
    // і для кожного призначення (кухня, бар, кальян) створюється окреме замовлення.
    public List<OrderDTO> createOrders(UUID billId, CreateOrderRequest req) {
        Bill bill = bills.findById(billId).orElseThrow(() -> new NotFoundException("Чек не знайдено"));
        if (bill.getStatus() != BillStatus.OPEN) {
            throw new BadRequestException("Чек уже закритий");
        }
        if (req.items() == null || req.items().isEmpty()) {
            throw new BadRequestException("Замовлення порожнє");
        }

        Map<UUID, MenuItem> cache = new HashMap<>();
        Map<Destination, Map<UUID, Integer>> grouped = new EnumMap<>(Destination.class);

        for (OrderLineRequest line : req.items()) {
            if (line.quantity() == null || line.quantity() < 1) {
                throw new BadRequestException("Кількість має бути більшою за 0");
            }
            MenuItem menuItem = cache.computeIfAbsent(line.menuItemId(),
                    id -> menuItems.findById(id).orElseThrow(() -> new NotFoundException("Страву не знайдено")));
            grouped.computeIfAbsent(menuItem.getCategory().getDestination(), d -> new LinkedHashMap<>())
                    .merge(menuItem.getId(), line.quantity(), Integer::sum);
        }

        List<OrderDTO> result = new ArrayList<>();
        for (Map.Entry<Destination, Map<UUID, Integer>> entry : grouped.entrySet()) {
            Order order = new Order();
            order.setBill(bill);
            order.setTable(bill.getTable());
            order.setDateTime(LocalDateTime.now());
            order.setComment(req.comment());
            order.setStatus(OrderStatus.NEW);
            order.setDestination(entry.getKey());
            order = orders.save(order);

            for (Map.Entry<UUID, Integer> line : entry.getValue().entrySet()) {
                OrderItem item = new OrderItem();
                item.setId(new OrderItemId(order.getId(), line.getKey()));
                item.setOrder(order);
                item.setMenuItem(cache.get(line.getKey()));
                item.setQuantity(line.getValue());
                order.getItems().add(orderItems.save(item));
            }
            result.add(OrderDTO.from(order));
        }
        return result;
    }

    public List<OrderDTO> getByBill(UUID billId) {
        return orders.findByBillIdOrderByDateTimeAsc(billId).stream().map(OrderDTO::from).toList();
    }

    // Черга для екрана кухаря / бармена
    public List<OrderDTO> getQueue(Destination destination) {
        return orders.findByDestinationAndStatusInAndBillStatusOrderByDateTimeAsc(
                        destination,
                        List.of(OrderStatus.NEW, OrderStatus.COOKING, OrderStatus.READY),
                        BillStatus.OPEN)
                .stream().map(OrderDTO::from).toList();
    }

    public OrderDTO changeStatus(UUID orderId, OrderStatus status) {
        Order order = find(orderId);
        if (status == null || status == OrderStatus.CANCELLED) {
            throw new BadRequestException("Для скасування використовуйте окрему дію адміністратора");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Замовлення скасоване");
        }
        order.setStatus(status);
        return OrderDTO.from(order);
    }

    // Лише адміністратор (перевіряється в контролері): офіціант не може видалити відправлене
    public OrderDTO cancel(UUID orderId) {
        Order order = find(orderId);
        order.setStatus(OrderStatus.CANCELLED);
        return OrderDTO.from(order);
    }

    private Order find(UUID id) {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("Замовлення не знайдено"));
    }
}
