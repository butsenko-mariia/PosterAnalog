package PresantationLayer.DTO;

import PersistanceLayer.Models.Ingredient;

import java.util.UUID;

public record IngredientDTO(UUID id, String name, Double amountInStock, String urlImage) {
    public static IngredientDTO from(Ingredient i) {
        return new IngredientDTO(i.getId(), i.getName(), i.getAmountInStock(), i.getUrlImage());
    }
}
