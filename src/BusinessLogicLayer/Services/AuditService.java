package BusinessLogicLayer.Services;

import PersistanceLayer.Models.AuditLog;
import PersistanceLayer.Repositories.AuditLogRepository;
import PresantationLayer.DTO.AuditLogDTO;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Журнал дій користувачів ("Фіксація дій користувачів системи")
@Service
@Transactional
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository logs;

    public void log(UserDTO user, String action, String details) {
        AuditLog entry = new AuditLog();
        entry.setDateTime(LocalDateTime.now());
        entry.setUserName(user == null ? "system" : user.name());
        entry.setAction(action);
        entry.setDetails(details);
        logs.save(entry);
    }

    // Останні 100 записів
    public List<AuditLogDTO> getLatest() {
        return logs.findTop100ByOrderByDateTimeDesc().stream().map(AuditLogDTO::from).toList();
    }
}
