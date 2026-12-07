package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.IngredientService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.IngredientDTO;
import PresantationLayer.DTO.Requests.AmountRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ingredients")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public List<IngredientDTO> getAll() {
        return ingredientService.getAll();
    }

    @PostMapping
    public IngredientDTO create(@RequestBody IngredientDTO dto) {
        return ingredientService.create(dto);
    }

    @PutMapping("/{id}")
    public IngredientDTO update(@PathVariable UUID id, @RequestBody IngredientDTO dto) {
        return ingredientService.update(id, dto);
    }

    // Надходження товару на склад
    @PostMapping("/{id}/receive")
    public IngredientDTO receive(@PathVariable UUID id, @RequestBody AmountRequest request) {
        return ingredientService.receive(id, request.amount());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        ingredientService.delete(id);
    }
}
