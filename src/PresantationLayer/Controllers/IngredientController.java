package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.IngredientService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.IngredientDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Довідник інгредієнтів і залишки. Надходження товару оформлюється через накладні (/api/supplies).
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

    // Інгредієнти, залишок яких не вищий за мінімальний запас
    @GetMapping("/critical")
    public List<IngredientDTO> getCritical() {
        return ingredientService.getCritical();
    }

    @PostMapping
    public IngredientDTO create(@RequestBody IngredientDTO dto) {
        return ingredientService.create(dto);
    }

    @PutMapping("/{id}")
    public IngredientDTO update(@PathVariable UUID id, @RequestBody IngredientDTO dto) {
        return ingredientService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        ingredientService.delete(id);
    }
}
