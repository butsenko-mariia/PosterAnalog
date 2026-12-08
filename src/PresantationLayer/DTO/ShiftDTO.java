package PresantationLayer.DTO;

import PersistanceLayer.Enums.ShiftStatus;
import PersistanceLayer.Models.Shift;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShiftDTO(UUID id, String openedBy, String closedBy, LocalDateTime openTime,
                       LocalDateTime closeTime, BigDecimal openingCash, ShiftStatus status) {
    public static ShiftDTO from(Shift s) {
        return new ShiftDTO(s.getId(), s.getOpenedBy().getName(),
                s.getClosedBy() == null ? null : s.getClosedBy().getName(),
                s.getOpenTime(), s.getCloseTime(), s.getOpeningCash(), s.getStatus());
    }
}
