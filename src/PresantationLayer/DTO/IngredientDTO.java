package PresantationLayer.DTO;

import PersistanceLayer.Models.Ingredient;

import java.math.BigDecimal;
import java.util.UUID;

// critical = залишок не вище мінімального запасу (поле лише для читання)
public record IngredientDTO(UUID id, String name, String unit, Double amountInStock, Double minStock,
                            BigDecimal costPerUnit, String urlImage, Boolean critical) {
    public static IngredientDTO from(Ingredient i) {
        boolean critical = i.getMinStock() != null && i.getAmountInStock() != null
                && i.getAmountInStock() <= i.getMinStock();
        return new IngredientDTO(i.getId(), i.getName(), i.getUnit(), i.getAmountInStock(), i.getMinStock(),
                i.getCostPerUnit(), i.getUrlImage(), critical);
    }
}
