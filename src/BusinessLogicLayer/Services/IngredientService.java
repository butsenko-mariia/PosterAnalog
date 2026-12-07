package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Models.Ingredient;
import PersistanceLayer.Repositories.IngredientRepository;
import PresantationLayer.DTO.IngredientDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public IngredientDTO create(IngredientDTO dto) {
        Ingredient ingredient = new Ingredient();
        ingredient.setName(dto.name());
        ingredient.setUrlImage(dto.urlImage());
        ingredient.setAmountInStock(dto.amountInStock() == null ? 0.0 : dto.amountInStock());
        return IngredientDTO.from(ingredients.save(ingredient));
    }

    public IngredientDTO update(UUID id, IngredientDTO dto) {
        Ingredient ingredient = find(id);
        ingredient.setName(dto.name());
        ingredient.setUrlImage(dto.urlImage());
        if (dto.amountInStock() != null) {
            ingredient.setAmountInStock(dto.amountInStock());
        }
        return IngredientDTO.from(ingredient);
    }

    // Ручне внесення надходження на склад (прибуткова накладна у спрощеному вигляді)
    public IngredientDTO receive(UUID id, Double amount) {
        if (amount == null || amount <= 0) {
            throw new BadRequestException("Кількість має бути більшою за 0");
        }
        Ingredient ingredient = find(id);
        ingredient.setAmountInStock(ingredient.getAmountInStock() + amount);
        return IngredientDTO.from(ingredient);
    }

    public void delete(UUID id) {
        if (!ingredients.existsById(id)) {
            throw new NotFoundException("Інгредієнт не знайдено");
        }
        ingredients.deleteById(id);
    }

    private Ingredient find(UUID id) {
        return ingredients.findById(id).orElseThrow(() -> new NotFoundException("Інгредієнт не знайдено"));
    }
}
