package PresantationLayer.DTO;

import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Models.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// timeout = замовлення ще не готове, а норма часу приготування вже минула
public record OrderDTO(UUID id, UUID billId, UUID tableId, String tableName, Destination destination,
                       OrderStatus status, LocalDateTime dateTime, String comment, boolean timeout,
                       List<Item> items) {

    public record Item(UUID menuItemId, String name, int quantity, BigDecimal price) {
    }

    public static OrderDTO from(Order o) {
        List<Item> items = o.getItems().stream()
                .map(i -> new Item(i.getMenuItem().getId(), i.getMenuItem().getName(), i.getQuantity(), i.getPrice()))
                .toList();

        int limit = o.getItems().stream()
                .map(i -> i.getMenuItem().getCookingTimeMinutes())
                .filter(Objects::nonNull)
                .max(Integer::compare)
                .orElse(15);
        boolean active = o.getStatus() == OrderStatus.NEW || o.getStatus() == OrderStatus.COOKING;
        boolean timeout = active && o.getDateTime() != null
                && LocalDateTime.now().isAfter(o.getDateTime().plusMinutes(limit));

        return new OrderDTO(o.getId(), o.getBill().getId(), o.getTable().getId(), o.getTable().getName(),
                o.getDestination(), o.getStatus(), o.getDateTime(), o.getComment(), timeout, items);
    }
}
