package PresantationLayer.DTO;

import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Enums.PaymentType;
import PersistanceLayer.Enums.UserRole;

import java.math.BigDecimal;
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

    public record SetClientRequest(UUID clientId) {
    }

    public record OrderLineRequest(UUID menuItemId, Integer quantity) {
    }

    public record CreateOrderRequest(List<OrderLineRequest> items, String comment) {
    }

    // CASH/CARD: сума береться з чека; MIXED: потрібні cashAmount і cardAmount
    public record PayRequest(PaymentType paymentType, BigDecimal cashAmount, BigDecimal cardAmount,
                             BigDecimal certificateAmount) {
    }

    public record StatusRequest(OrderStatus status) {
    }

    public record OpenShiftRequest(BigDecimal openingCash) {
    }

    public record SupplyLineRequest(UUID ingredientId, Double quantity, BigDecimal pricePerUnit) {
    }

    public record SupplyRequest(String supplier, String comment, List<SupplyLineRequest> items) {
    }

    public record InventoryLineRequest(UUID ingredientId, Double actualQuantity) {
    }

    public record InventoryRequest(String comment, List<InventoryLineRequest> items) {
    }
}
