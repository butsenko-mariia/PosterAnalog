package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.ShiftService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.Requests.OpenShiftRequest;
import PresantationLayer.DTO.ShiftDTO;
import PresantationLayer.DTO.UserDTO;
import PresantationLayer.DTO.ZReportDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shifts")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    // Поточна відкрита зміна; 204, якщо зміна не відкрита (бачить і офіціант)
    @GetMapping("/current")
    @RequireRole({UserRole.ADMIN, UserRole.WAITER})
    public ResponseEntity<ShiftDTO> current() {
        return shiftService.current().map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/open")
    public ShiftDTO open(@RequestBody(required = false) OpenShiftRequest request,
                         @RequestAttribute("currentUser") UserDTO admin) {
        return shiftService.open(admin, request == null ? null : request.openingCash());
    }

    // Закриття зміни повертає Z-звіт
    @PostMapping("/close")
    public ZReportDTO close(@RequestAttribute("currentUser") UserDTO admin) {
        return shiftService.close(admin);
    }

    @GetMapping
    public List<ShiftDTO> list() {
        return shiftService.list();
    }

    @GetMapping("/{id}/report")
    public ZReportDTO report(@PathVariable UUID id) {
        return shiftService.report(id);
    }
}
