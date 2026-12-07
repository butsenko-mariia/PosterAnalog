package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.TableService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.TableDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @GetMapping
    public List<TableDTO> getAll() {
        return tableService.getAll();
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public TableDTO create(@RequestBody TableDTO dto) {
        return tableService.create(dto);
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public TableDTO update(@PathVariable UUID id, @RequestBody TableDTO dto) {
        return tableService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        tableService.delete(id);
    }
}
