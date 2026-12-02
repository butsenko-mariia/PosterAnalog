package PresantationLayer.DTO;

import PersistanceLayer.Models.Recipe;

import java.util.List;
import java.util.UUID;

// Технологічна карта страви: список інгредієнтів і їх кількість на порцію
public record RecipeDTO(UUID id, UUID menuItemId, String urlImage, List<Line> ingredients) {

    public record Line(UUID ingredientId, String ingredientName, Double amount) {
    }

    public static RecipeDTO from(Recipe r) {
        List<Line> lines = r.getIngredients().stream()
                .map(ri -> new Line(ri.getIngredient().getId(), ri.getIngredient().getName(), ri.getAmount()))
                .toList();
        return new RecipeDTO(r.getId(), r.getMenuItem().getId(), r.getUrlImage(), lines);
    }
}
