package PresantationLayer.DTO;

import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Models.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDTO(UUID id, UUID billId, UUID tableId, String tableName, Destination destination,
                       OrderStatus status, LocalDateTime dateTime, String comment, List<Item> items) {

    public record Item(UUID menuItemId, String name, int quantity, BigDecimal price) {
    }

    public static OrderDTO from(Order o) {
        List<Item> items = o.getItems().stream()
                .map(i -> new Item(i.getMenuItem().getId(), i.getMenuItem().getName(),
                        i.getQuantity(), i.getMenuItem().getPrice()))
                .toList();
        return new OrderDTO(o.getId(), o.getBill().getId(), o.getTable().getId(), o.getTable().getName(),
                o.getDestination(), o.getStatus(), o.getDateTime(), o.getComment(), items);
    }
}
