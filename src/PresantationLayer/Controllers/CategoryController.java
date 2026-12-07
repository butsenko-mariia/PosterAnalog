package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.MenuService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.CategoryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final MenuService menuService;

    @GetMapping
    public List<CategoryDTO> getAll() {
        return menuService.getCategories();
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public CategoryDTO create(@RequestBody CategoryDTO dto) {
        return menuService.createCategory(dto);
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public CategoryDTO update(@PathVariable UUID id, @RequestBody CategoryDTO dto) {
        return menuService.updateCategory(id, dto);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        menuService.deleteCategory(id);
    }
}
