package PersistanceLayer.Repositories;

import PersistanceLayer.Models.RecipeIngredient;
import PersistanceLayer.Models.RecipeIngredientId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, RecipeIngredientId> {
}
