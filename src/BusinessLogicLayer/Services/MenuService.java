package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Models.*;
import PersistanceLayer.Repositories.*;
import PresantationLayer.DTO.CategoryDTO;
import PresantationLayer.DTO.MenuItemDTO;
import PresantationLayer.DTO.RecipeDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class MenuService {

    private final CategoryRepository categories;
    private final MenuItemRepository menuItems;
    private final RecipeRepository recipes;
    private final RecipeIngredientRepository recipeIngredients;
    private final IngredientRepository ingredients;
    private final StockService stock;

    // ---------- Категорії ----------

    public List<CategoryDTO> getCategories() {
        return categories.findAll().stream().map(CategoryDTO::from).toList();
    }

    public CategoryDTO createCategory(CategoryDTO dto) {
        Category category = new Category();
        applyCategory(category, dto);
        return CategoryDTO.from(categories.save(category));
    }

    public CategoryDTO updateCategory(UUID id, CategoryDTO dto) {
        Category category = findCategory(id);
        applyCategory(category, dto);
        return CategoryDTO.from(category);
    }

    public void deleteCategory(UUID id) {
        categories.delete(findCategory(id));
    }

    private void applyCategory(Category category, CategoryDTO dto) {
        category.setName(dto.name());
        category.setUrlImage(dto.urlImage());
        category.setDestination(dto.destination() == null ? Destination.KITCHEN : dto.destination());
    }

    private Category findCategory(UUID id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Категорію не знайдено"));
    }

    // ---------- Страви ----------

    // Фільтр за категорією або пошук за ключовим словом; без параметрів повертає все меню
    public List<MenuItemDTO> getMenuItems(UUID categoryId, String search) {
        List<MenuItem> result;
        if (categoryId != null) {
            result = menuItems.findByCategoryId(categoryId);
        } else if (search != null && !search.isBlank()) {
            result = menuItems.findByNameContainingIgnoreCase(search);
        } else {
            result = menuItems.findAll();
        }
        return result.stream().map(this::toDto).toList();
    }

    public MenuItemDTO getMenuItem(UUID id) {
        return toDto(findMenuItem(id));
    }

    public MenuItemDTO createMenuItem(MenuItemDTO dto) {
        MenuItem item = new MenuItem();
        applyMenuItem(item, dto);
        return toDto(menuItems.save(item));
    }

    public MenuItemDTO updateMenuItem(UUID id, MenuItemDTO dto) {
        MenuItem item = findMenuItem(id);
        applyMenuItem(item, dto);
        return toDto(item);
    }

    public void deleteMenuItem(UUID id) {
        menuItems.delete(findMenuItem(id));
    }

    private MenuItemDTO toDto(MenuItem item) {
        return MenuItemDTO.from(item, stock.hasEnough(item.getId(), 1));
    }

    private void applyMenuItem(MenuItem item, MenuItemDTO dto) {
        if (dto.price() == null || dto.price().signum() < 0) {
            throw new BadRequestException("Вкажіть коректну ціну");
        }
        item.setCategory(findCategory(dto.categoryId()));
        item.setName(dto.name());
        item.setUrlImage(dto.urlImage());
        item.setWeight(dto.weight());
        item.setPrice(dto.price());
        item.setDescription(dto.description());
        if (dto.cookingTimeMinutes() != null) {
            item.setCookingTimeMinutes(dto.cookingTimeMinutes());
        }
        if (dto.enabled() != null) {
            item.setEnabled(dto.enabled());
        }
    }

    private MenuItem findMenuItem(UUID id) {
        return menuItems.findById(id).orElseThrow(() -> new NotFoundException("Страву не знайдено"));
    }

    // ---------- Технологічна карта ----------

    public RecipeDTO getRecipe(UUID menuItemId) {
        findMenuItem(menuItemId);
        return recipes.findByMenuItemId(menuItemId)
                .map(RecipeDTO::from)
                .orElse(new RecipeDTO(null, menuItemId, null, List.of()));
    }

    // Зберігає склад страви: оновлює наявні рядки, додає нові, прибирає зайві
    public RecipeDTO saveRecipe(UUID menuItemId, RecipeDTO dto) {
        MenuItem item = findMenuItem(menuItemId);
        Recipe recipe = recipes.findByMenuItemId(menuItemId).orElseGet(() -> {
            Recipe r = new Recipe();
            r.setMenuItem(item);
            return recipes.save(r);
        });
        recipe.setUrlImage(dto.urlImage());

        Map<UUID, RecipeIngredient> existing = recipe.getIngredients().stream()
                .collect(Collectors.toMap(ri -> ri.getIngredient().getId(), Function.identity()));
        Set<UUID> keep = new HashSet<>();

        for (RecipeDTO.Line line : dto.ingredients() == null ? List.<RecipeDTO.Line>of() : dto.ingredients()) {
            keep.add(line.ingredientId());
            RecipeIngredient ri = existing.get(line.ingredientId());
            boolean isNew = ri == null;
            if (isNew) {
                Ingredient ingredient = ingredients.findById(line.ingredientId())
                        .orElseThrow(() -> new NotFoundException("Інгредієнт не знайдено"));
                ri = new RecipeIngredient();
                ri.setId(new RecipeIngredientId(recipe.getId(), ingredient.getId()));
                ri.setRecipe(recipe);
                ri.setIngredient(ingredient);
            }
            ri.setAmount(line.amount());
            ri = recipeIngredients.save(ri);
            if (isNew) {
                recipe.getIngredients().add(ri);
            }
        }

        for (RecipeIngredient old : new ArrayList<>(recipe.getIngredients())) {
            if (!keep.contains(old.getIngredient().getId())) {
                recipe.getIngredients().remove(old);
                recipeIngredients.delete(old);
            }
        }
        return RecipeDTO.from(recipe);
    }
}
