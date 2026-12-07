package PersistanceLayer.Models;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

// Складений первинний ключ (recipe_id, ingredient_id)
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class RecipeIngredientId implements Serializable {
    private UUID recipeId;
    private UUID ingredientId;
}
