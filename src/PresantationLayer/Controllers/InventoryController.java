package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.InventoryService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.InventoryDTO;
import PresantationLayer.DTO.Requests.InventoryRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventories")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public InventoryDTO create(@RequestBody InventoryRequest request, @RequestAttribute("currentUser") UserDTO user) {
        return inventoryService.create(request, user);
    }

    @GetMapping
    public List<InventoryDTO> getAll() {
        return inventoryService.getAll();
    }

    @GetMapping("/{id}")
    public InventoryDTO get(@PathVariable UUID id) {
        return inventoryService.get(id);
    }
}
