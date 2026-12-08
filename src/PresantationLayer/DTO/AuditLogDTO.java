package PresantationLayer.DTO;

import PersistanceLayer.Models.AuditLog;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditLogDTO(UUID id, LocalDateTime dateTime, String userName, String action, String details) {
    public static AuditLogDTO from(AuditLog a) {
        return new AuditLogDTO(a.getId(), a.getDateTime(), a.getUserName(), a.getAction(), a.getDetails());
    }
}
