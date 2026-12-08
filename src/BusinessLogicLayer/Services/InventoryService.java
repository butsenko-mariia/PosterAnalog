package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Models.Ingredient;
import PersistanceLayer.Models.Inventory;
import PersistanceLayer.Models.InventoryItem;
import PersistanceLayer.Repositories.IngredientRepository;
import PersistanceLayer.Repositories.InventoryRepository;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.InventoryDTO;
import PresantationLayer.DTO.Requests.InventoryLineRequest;
import PresantationLayer.DTO.Requests.InventoryRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Інвентаризація: фіксуємо системний і фактичний залишок, різниця = нестача/надлишок
@Service
@Transactional
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventories;
    private final IngredientRepository ingredients;
    private final UserRepository users;
    private final AuditService audit;

    public InventoryDTO create(InventoryRequest req, UserDTO actor) {
        if (req.items() == null || req.items().isEmpty()) {
            throw new BadRequestException("Додайте хоча б один інгредієнт");
        }
        Inventory inventory = new Inventory();
        inventory.setDateTime(LocalDateTime.now());
        inventory.setComment(req.comment());
        inventory.setUser(users.findById(actor.id()).orElseThrow(() -> new NotFoundException("Працівника не знайдено")));

        for (InventoryLineRequest line : req.items()) {
            if (line.actualQuantity() == null || line.actualQuantity() < 0) {
                throw new BadRequestException("Фактична кількість не може бути від'ємною");
            }
            Ingredient ingredient = ingredients.findById(line.ingredientId())
                    .orElseThrow(() -> new NotFoundException("Інгредієнт не знайдено"));

            InventoryItem item = new InventoryItem();
            item.setInventory(inventory);
            item.setIngredient(ingredient);
            item.setSystemQuantity(ingredient.getAmountInStock());
            item.setActualQuantity(line.actualQuantity());
            inventory.getItems().add(item);

            // Після інвентаризації системний залишок вирівнюється до фактичного
            ingredient.setAmountInStock(line.actualQuantity());
        }
        Inventory saved = inventories.save(inventory);
        audit.log(actor, "INVENTORY_DONE", "Інгредієнтів перевірено: " + req.items().size());
        return InventoryDTO.from(saved);
    }

    public List<InventoryDTO> getAll() {
        return inventories.findAllByOrderByDateTimeDesc().stream().map(InventoryDTO::from).toList();
    }

    public InventoryDTO get(UUID id) {
        return InventoryDTO.from(inventories.findById(id)
                .orElseThrow(() -> new NotFoundException("Інвентаризацію не знайдено")));
    }
}
