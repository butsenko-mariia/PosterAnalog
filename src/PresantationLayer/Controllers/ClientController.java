package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.ClientService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.ClientDTO;
import PresantationLayer.DTO.ClientStatsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clients")
@RequireRole({UserRole.WAITER, UserRole.ADMIN})
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    // GET /api/clients?search=0996 (за ПІБ або телефоном)
    @GetMapping
    public List<ClientDTO> search(@RequestParam(required = false) String search) {
        return clientService.search(search);
    }

    @GetMapping("/{id}")
    public ClientDTO get(@PathVariable UUID id) {
        return clientService.get(id);
    }

    @PostMapping
    public ClientDTO create(@RequestBody ClientDTO dto) {
        return clientService.create(dto);
    }

    @PutMapping("/{id}")
    public ClientDTO update(@PathVariable UUID id, @RequestBody ClientDTO dto) {
        return clientService.update(id, dto);
    }

    // Кнопка "View statistic"
    @GetMapping("/{id}/statistic")
    public ClientStatsDTO statistic(@PathVariable UUID id) {
        return clientService.statistics(id);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        clientService.delete(id);
    }
}
