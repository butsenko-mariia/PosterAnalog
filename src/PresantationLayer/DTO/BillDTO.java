package PresantationLayer.DTO;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Чек: lines = зведені позиції (Position / Amount / Price), total = сума до сплати
public record BillDTO(UUID id, UUID tableId, String tableName, String waiter,
                      LocalDateTime openTime, LocalDateTime closeTime,
                      PaymentType paymentType, BillStatus status,
                      BigDecimal total, List<Line> lines) {

    public record Line(UUID menuItemId, String name, int quantity, BigDecimal price, BigDecimal sum) {
    }
}
