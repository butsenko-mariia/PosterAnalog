package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.SupplyService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.Requests.SupplyRequest;
import PresantationLayer.DTO.SupplyDTO;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/supplies")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;

    @PostMapping
    public SupplyDTO create(@RequestBody SupplyRequest request, @RequestAttribute("currentUser") UserDTO user) {
        return supplyService.create(request, user);
    }

    @GetMapping
    public List<SupplyDTO> getAll() {
        return supplyService.getAll();
    }

    @GetMapping("/{id}")
    public SupplyDTO get(@PathVariable UUID id) {
        return supplyService.get(id);
    }
}
