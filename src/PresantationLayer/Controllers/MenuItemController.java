package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.MenuService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.MenuItemDTO;
import PresantationLayer.DTO.RecipeDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuService menuService;

    // GET /api/menu-items?categoryId=...  або  ?search=текст
    @GetMapping
    public List<MenuItemDTO> getAll(@RequestParam(required = false) UUID categoryId,
                                    @RequestParam(required = false) String search) {
        return menuService.getMenuItems(categoryId, search);
    }

    @GetMapping("/{id}")
    public MenuItemDTO getOne(@PathVariable UUID id) {
        return menuService.getMenuItem(id);
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public MenuItemDTO create(@RequestBody MenuItemDTO dto) {
        return menuService.createMenuItem(dto);
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public MenuItemDTO update(@PathVariable UUID id, @RequestBody MenuItemDTO dto) {
        return menuService.updateMenuItem(id, dto);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        menuService.deleteMenuItem(id);
    }

    // Технологічна карта страви
    @GetMapping("/{id}/recipe")
    public RecipeDTO getRecipe(@PathVariable UUID id) {
        return menuService.getRecipe(id);
    }

    @PutMapping("/{id}/recipe")
    @RequireRole(UserRole.ADMIN)
    public RecipeDTO saveRecipe(@PathVariable UUID id, @RequestBody RecipeDTO dto) {
        return menuService.saveRecipe(id, dto);
    }
}
