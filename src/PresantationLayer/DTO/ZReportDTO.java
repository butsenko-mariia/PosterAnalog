package PresantationLayer.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// Внутрішній Z-звіт за касову зміну
public record ZReportDTO(UUID shiftId, LocalDateTime openTime, LocalDateTime closeTime,
                         String openedBy, String closedBy, BigDecimal openingCash,
                         int billsCount, int cancelledCount,
                         BigDecimal revenue, BigDecimal cash, BigDecimal card,
                         BigDecimal discounts, BigDecimal certificates, BigDecimal cashInDrawer) {
}
