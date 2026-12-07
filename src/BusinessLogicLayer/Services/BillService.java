package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Enums.PaymentType;
import PersistanceLayer.Enums.TableStatus;
import PersistanceLayer.Models.*;
import PersistanceLayer.Repositories.*;
import PresantationLayer.DTO.BillDTO;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class BillService {

    private final BillRepository bills;
    private final TableRepository tables;
    private final UserRepository users;
    private final RecipeRepository recipes;

    // Відкриває чек на стіл (або повертає вже відкритий)
    public BillDTO open(UUID tableId, UserDTO waiter) {
        RestaurantTable table = tables.findById(tableId).orElseThrow(() -> new NotFoundException("Стіл не знайдено"));
        Optional<Bill> existing = bills.findByTableIdAndStatus(tableId, BillStatus.OPEN);
        if (existing.isPresent()) {
            return toDto(existing.get());
        }
        Bill bill = new Bill();
        bill.setTable(table);
        bill.setUser(users.findById(waiter.id()).orElseThrow(() -> new NotFoundException("Працівника не знайдено")));
        bill.setOpenTime(LocalDateTime.now());
        bill.setStatus(BillStatus.OPEN);
        table.setStatus(TableStatus.OCCUPIED);
        return toDto(bills.save(bill));
    }

    public BillDTO get(UUID id) {
        return toDto(find(id));
    }

    // status = OPEN -> відкриті чеки, PAID -> архів чеків
    public List<BillDTO> getByStatus(BillStatus status) {
        return bills.findByStatusOrderByOpenTimeDesc(status).stream().map(this::toDto).toList();
    }

    // Оплата: закриваємо чек, списуємо інгредієнти зі складу, звільняємо стіл
    public BillDTO pay(UUID id, PaymentType paymentType) {
        if (paymentType == null) {
            throw new BadRequestException("Оберіть тип оплати");
        }
        Bill bill = find(id);
        if (bill.getStatus() != BillStatus.OPEN) {
            throw new BadRequestException("Чек уже закритий");
        }

        for (Order order : bill.getOrders()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                int quantity = item.getQuantity();
                recipes.findByMenuItemId(item.getMenuItem().getId()).ifPresent(recipe ->
                        recipe.getIngredients().forEach(ri -> {
                            Ingredient ingredient = ri.getIngredient();
                            ingredient.setAmountInStock(ingredient.getAmountInStock() - ri.getAmount() * quantity);
                        }));
            }
        }

        bill.setPaymentType(paymentType);
        bill.setCloseTime(LocalDateTime.now());
        bill.setStatus(BillStatus.PAID);
        bill.getTable().setStatus(TableStatus.FREE);
        return toDto(bill);
    }

    // "Закрити без оплати" (лише адміністратор): усі замовлення скасовуються, склад не чіпаємо
    public BillDTO cancel(UUID id) {
        Bill bill = find(id);
        if (bill.getStatus() != BillStatus.OPEN) {
            throw new BadRequestException("Чек уже закритий");
        }
        bill.getOrders().forEach(o -> o.setStatus(OrderStatus.CANCELLED));
        bill.setCloseTime(LocalDateTime.now());
        bill.setStatus(BillStatus.CANCELLED);
        bill.getTable().setStatus(TableStatus.FREE);
        return toDto(bill);
    }

    private Bill find(UUID id) {
        return bills.findById(id).orElseThrow(() -> new NotFoundException("Чек не знайдено"));
    }

    // Збирає зведені позиції чека (однакові страви з різних відправлень складаються) та суму
    private BillDTO toDto(Bill bill) {
        Map<UUID, BillDTO.Line> lines = new LinkedHashMap<>();
        for (Order order : bill.getOrders()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                MenuItem menuItem = item.getMenuItem();
                int quantity = item.getQuantity();
                BillDTO.Line line = new BillDTO.Line(menuItem.getId(), menuItem.getName(), quantity,
                        menuItem.getPrice(), menuItem.getPrice().multiply(BigDecimal.valueOf(quantity)));
                lines.merge(menuItem.getId(), line, (a, b) -> {
                    int total = a.quantity() + b.quantity();
                    return new BillDTO.Line(a.menuItemId(), a.name(), total, a.price(),
                            a.price().multiply(BigDecimal.valueOf(total)));
                });
            }
        }
        BigDecimal total = lines.values().stream().map(BillDTO.Line::sum).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new BillDTO(bill.getId(), bill.getTable().getId(), bill.getTable().getName(), bill.getUser().getName(),
                bill.getOpenTime(), bill.getCloseTime(), bill.getPaymentType(), bill.getStatus(),
                total, new ArrayList<>(lines.values()));
    }
}
