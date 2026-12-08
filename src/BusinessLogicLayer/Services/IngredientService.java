package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Models.Ingredient;
import PersistanceLayer.Repositories.IngredientRepository;
import PresantationLayer.DTO.IngredientDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredients;

    public List<IngredientDTO> getAll() {
        return ingredients.findAll().stream().map(IngredientDTO::from).toList();
    }

    // Моніторинг критичних залишків
    public List<IngredientDTO> getCritical() {
        return getAll().stream().filter(IngredientDTO::critical).toList();
    }

    public IngredientDTO create(IngredientDTO dto) {
        Ingredient ingredient = new Ingredient();
        apply(ingredient, dto);
        return IngredientDTO.from(ingredients.save(ingredient));
    }

    public IngredientDTO update(UUID id, IngredientDTO dto) {
        Ingredient ingredient = ingredients.findById(id)
                .orElseThrow(() -> new NotFoundException("Інгредієнт не знайдено"));
        apply(ingredient, dto);
        return IngredientDTO.from(ingredient);
    }

    public void delete(UUID id) {
        if (!ingredients.existsById(id)) {
            throw new NotFoundException("Інгредієнт не знайдено");
        }
        ingredients.deleteById(id);
    }

    // Залишок змінюється через накладні та інвентаризацію, але при створенні його можна задати
    private void apply(Ingredient ingredient, IngredientDTO dto) {
        ingredient.setName(dto.name());
        ingredient.setUrlImage(dto.urlImage());
        if (dto.unit() != null) {
            ingredient.setUnit(dto.unit());
        }
        if (dto.minStock() != null) {
            ingredient.setMinStock(dto.minStock());
        }
        if (dto.costPerUnit() != null) {
            ingredient.setCostPerUnit(dto.costPerUnit());
        }
        if (dto.amountInStock() != null) {
            ingredient.setAmountInStock(dto.amountInStock());
        }
    }
}
