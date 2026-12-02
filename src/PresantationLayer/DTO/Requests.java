package PresantationLayer.DTO;

import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Enums.PaymentType;
import PersistanceLayer.Enums.UserRole;

import java.util.List;
import java.util.UUID;

// Усі вхідні тіла запитів в одному файлі, щоб не плодити класи
public final class Requests {
    private Requests() {
    }

    public record LoginRequest(String pin) {
    }

    public record LoginResponse(String token, UserDTO user) {
    }

    public record UserRequest(String name, String pin, UserRole role) {
    }

    public record OpenBillRequest(UUID tableId) {
    }

    public record OrderLineRequest(UUID menuItemId, Integer quantity) {
    }

    public record CreateOrderRequest(List<OrderLineRequest> items, String comment) {
    }

    public record PayRequest(PaymentType paymentType) {
    }

    public record StatusRequest(OrderStatus status) {
    }

    public record AmountRequest(Double amount) {
    }
}
