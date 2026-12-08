package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Models.Ingredient;
import PersistanceLayer.Models.Supply;
import PersistanceLayer.Models.SupplyItem;
import PersistanceLayer.Repositories.IngredientRepository;
import PersistanceLayer.Repositories.SupplyRepository;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.Requests.SupplyLineRequest;
import PresantationLayer.DTO.Requests.SupplyRequest;
import PresantationLayer.DTO.SupplyDTO;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Прибуткові накладні: прийом товару на склад
@Service
@Transactional
@RequiredArgsConstructor
public class SupplyService {

    private final SupplyRepository supplies;
    private final IngredientRepository ingredients;
    private final UserRepository users;
    private final AuditService audit;

    public SupplyDTO create(SupplyRequest req, UserDTO actor) {
        if (req.items() == null || req.items().isEmpty()) {
            throw new BadRequestException("Накладна порожня");
        }
        Supply supply = new Supply();
        supply.setSupplier(req.supplier());
        supply.setComment(req.comment());
        supply.setDateTime(LocalDateTime.now());
        supply.setUser(users.findById(actor.id()).orElseThrow(() -> new NotFoundException("Працівника не знайдено")));

        for (SupplyLineRequest line : req.items()) {
            if (line.quantity() == null || line.quantity() <= 0) {
                throw new BadRequestException("Кількість має бути більшою за 0");
            }
            Ingredient ingredient = ingredients.findById(line.ingredientId())
                    .orElseThrow(() -> new NotFoundException("Інгредієнт не знайдено"));
            BigDecimal price = line.pricePerUnit() == null ? BigDecimal.ZERO : line.pricePerUnit();

            SupplyItem item = new SupplyItem();
            item.setSupply(supply);
            item.setIngredient(ingredient);
            item.setQuantity(line.quantity());
            item.setPricePerUnit(price);
            supply.getItems().add(item);

            // Збільшуємо залишок і оновлюємо собівартість за останньою ціною закупівлі
            ingredient.setAmountInStock(ingredient.getAmountInStock() + line.quantity());
            if (price.signum() > 0) {
                ingredient.setCostPerUnit(price);
            }
        }
        Supply saved = supplies.save(supply);
        audit.log(actor, "SUPPLY_RECEIVED", "Постачальник: " + req.supplier() + ", позицій: " + req.items().size());
        return SupplyDTO.from(saved);
    }

    public List<SupplyDTO> getAll() {
        return supplies.findAllByOrderByDateTimeDesc().stream().map(SupplyDTO::from).toList();
    }

    public SupplyDTO get(UUID id) {
        return SupplyDTO.from(supplies.findById(id).orElseThrow(() -> new NotFoundException("Накладну не знайдено")));
    }
}
