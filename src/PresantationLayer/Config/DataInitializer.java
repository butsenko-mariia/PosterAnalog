package PresantationLayer.Config;

import BusinessLogicLayer.Services.IngredientService;
import BusinessLogicLayer.Services.MenuService;
import BusinessLogicLayer.Services.TableService;
import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.UserRole;
import PersistanceLayer.Models.User;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.CategoryDTO;
import PresantationLayer.DTO.IngredientDTO;
import PresantationLayer.DTO.MenuItemDTO;
import PresantationLayer.DTO.RecipeDTO;
import PresantationLayer.DTO.TableDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Демонстраційні дані, щоб було що показати одразу після запуску. ПРИБЕРИ перед здачею/деплоєм.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TableService tableService;
    private final MenuService menuService;
    private final IngredientService ingredientService;

    @Override
    public void run(String... args) {
        seedUsers();
        seedTables();
        seedMenu();
    }

    private void seedUsers() {
        if (users.count() > 0) {
            return;
        }
        user("Адміністратор", "0000", UserRole.ADMIN);
        user("Офіціант", "1111", UserRole.WAITER);
        user("Кухар", "2222", UserRole.COOK);
        user("Бармен", "3333", UserRole.BARTENDER);
    }

    private void user(String name, String pin, UserRole role) {
        User u = new User();
        u.setName(name);
        u.setPassword(encoder.encode(pin));
        u.setRole(role);
        users.save(u);
    }

    // Координати відповідають макету плану залу
    private void seedTables() {
        if (!tableService.getAll().isEmpty()) {
            return;
        }
        double[][] positions = {{122, 233}, {195, 362}, {298, 362}, {403, 362}, {322, 233}, {470, 233}};
        for (int i = 0; i < positions.length; i++) {
            tableService.create(new TableDTO(null, String.valueOf(i + 1), "Main hall",
                    positions[i][0], positions[i][1], null));
        }
    }

    private void seedMenu() {
        if (!menuService.getCategories().isEmpty()) {
            return;
        }
        IngredientDTO lettuce = ingredientService.create(new IngredientDTO(null, "Romaine lettuce", "г",
                5000.0, 500.0, new BigDecimal("0.12"), null, null));
        IngredientDTO chicken = ingredientService.create(new IngredientDTO(null, "Chicken fillet", "г",
                3000.0, 500.0, new BigDecimal("0.25"), null, null));
        IngredientDTO vodka = ingredientService.create(new IngredientDTO(null, "Vodka", "мл",
                8000.0, 1000.0, new BigDecimal("0.04"), null, null));

        CategoryDTO bar = menuService.createCategory(new CategoryDTO(null, "Bar", null, Destination.BAR));
        CategoryDTO kitchen = menuService.createCategory(new CategoryDTO(null, "Kitchen", null, Destination.KITCHEN));
        CategoryDTO hookah = menuService.createCategory(new CategoryDTO(null, "Hookah", null, Destination.HOOKAH));

        MenuItemDTO martini = item(bar.id(), "Pink martini", "300.00", 5);
        item(bar.id(), "Cherry phantom", "280.00", 5);
        item(bar.id(), "Bloody Mary", "250.00", 5);
        MenuItemDTO salad = item(kitchen.id(), "Cesar salad", "260.00", 15);
        item(kitchen.id(), "Wine plate", "260.00", 10);
        item(hookah.id(), "Classic hookah", "500.00", 10);

        // Технологічні карти: за ними інгредієнти списуються під час оплати
        menuService.saveRecipe(salad.id(), new RecipeDTO(null, salad.id(), null, List.of(
                new RecipeDTO.Line(lettuce.id(), null, 120.0),
                new RecipeDTO.Line(chicken.id(), null, 100.0))));
        menuService.saveRecipe(martini.id(), new RecipeDTO(null, martini.id(), null, List.of(
                new RecipeDTO.Line(vodka.id(), null, 50.0))));
    }

    private MenuItemDTO item(UUID categoryId, String name, String price, int cookingMinutes) {
        return menuService.createMenuItem(new MenuItemDTO(null, categoryId, name, null, null,
                new BigDecimal(price), null, cookingMinutes, true, null));
    }
}
