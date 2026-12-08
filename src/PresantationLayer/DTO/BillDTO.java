package PresantationLayer.DTO;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// subtotal - сума позицій; total - до сплати після знижки та сертифіката
public record BillDTO(UUID id, UUID tableId, String tableName, String waiter, UUID shiftId,
                      UUID clientId, String clientName,
                      LocalDateTime openTime, LocalDateTime closeTime,
                      PaymentType paymentType, BillStatus status,
                      BigDecimal subtotal, BigDecimal discountPercent, BigDecimal discountAmount,
                      BigDecimal certificateAmount, BigDecimal total,
                      BigDecimal cashAmount, BigDecimal cardAmount, List<Line> lines) {

    public record Line(UUID menuItemId, String name, int quantity, BigDecimal price, BigDecimal sum) {
    }
}
