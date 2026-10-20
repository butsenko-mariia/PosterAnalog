package PersistanceLayer.Models;

import PersistanceLayer.Enums.PaymentType;

import java.time.LocalDateTime;
import java.util.*;

public class Bill {
    private UUID id;
    private List<Order> orders = new ArrayList<>();
    private Table table;
    private User user;
    private LocalDateTime openTime;
    private LocalDateTime closeTime;
    private PaymentType paymentType;
}