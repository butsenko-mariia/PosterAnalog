package BusinessLogicLayer.Services;

import PersistanceLayer.Models.Ingredient;
import PersistanceLayer.Models.RecipeIngredient;
import PersistanceLayer.Repositories.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

// Усе, що пов'язане з технологічними картами та залишками інгредієнтів
@Service
@Transactional
@RequiredArgsConstructor
public class StockService {

    private final RecipeRepository recipes;

    // Чи вистачає інгредієнтів на задану кількість порцій (страва без техкарти вважається доступною)
    public boolean hasEnough(UUID menuItemId, int quantity) {
        return recipes.findByMenuItemId(menuItemId)
                .map(r -> r.getIngredients().stream()
                        .allMatch(ri -> ri.getIngredient().getAmountInStock() >= amount(ri) * quantity))
                .orElse(true);
    }

    // Собівартість однієї порції за поточними цінами інгредієнтів
    public BigDecimal unitCost(UUID menuItemId) {
        return recipes.findByMenuItemId(menuItemId)
                .map(r -> r.getIngredients().stream()
                        .map(ri -> ri.getIngredient().getCostPerUnit().multiply(BigDecimal.valueOf(amount(ri))))
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .orElse(BigDecimal.ZERO);
    }

    // Автоматичне списання інгредієнтів під час продажу
    public void writeOff(UUID menuItemId, int quantity) {
        recipes.findByMenuItemId(menuItemId).ifPresent(r -> r.getIngredients().forEach(ri -> {
            Ingredient ingredient = ri.getIngredient();
            ingredient.setAmountInStock(ingredient.getAmountInStock() - amount(ri) * quantity);
        }));
    }

    private double amount(RecipeIngredient ri) {
        return ri.getAmount() == null ? 0.0 : ri.getAmount();
    }
}
