package PersistanceLayer.Models;

import PersistanceLayer.Enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Order {
    private UUID id;
    private LocalDateTime dateTime;
    private Table table;
    private Map<MenuItem, Integer> menuItems = new HashMap<>();
    private String comment;
    private OrderStatus status;
}



