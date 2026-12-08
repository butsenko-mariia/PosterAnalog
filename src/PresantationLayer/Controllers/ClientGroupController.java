package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.ClientService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.ClientGroupDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/client-groups")
@RequiredArgsConstructor
public class ClientGroupController {

    private final ClientService clientService;

    @GetMapping
    @RequireRole({UserRole.WAITER, UserRole.ADMIN})
    public List<ClientGroupDTO> getAll() {
        return clientService.getGroups();
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public ClientGroupDTO create(@RequestBody ClientGroupDTO dto) {
        return clientService.createGroup(dto);
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public ClientGroupDTO update(@PathVariable UUID id, @RequestBody ClientGroupDTO dto) {
        return clientService.updateGroup(id, dto);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        clientService.deleteGroup(id);
    }
}
