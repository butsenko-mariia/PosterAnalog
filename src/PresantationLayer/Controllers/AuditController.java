package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.AuditService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.AuditLogDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    // Журнал дій користувачів (останні 100 записів)
    @GetMapping
    public List<AuditLogDTO> latest() {
        return auditService.getLatest();
    }
}
