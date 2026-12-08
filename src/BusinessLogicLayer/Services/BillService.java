package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.*;
import PersistanceLayer.Models.*;
import PersistanceLayer.Repositories.*;
import PresantationLayer.DTO.BillDTO;
import PresantationLayer.DTO.Requests.PayRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class BillService {

    private final BillRepository bills;
    private final TableRepository tables;
    private final UserRepository users;
    private final ShiftRepository shifts;
    private final ClientRepository clients;
    private final StockService stock;
    private final AuditService audit;

    // Відкриває чек на стіл (або повертає вже відкритий). Потрібна відкрита касова зміна.
    public BillDTO open(UUID tableId, UserDTO waiter) {
        RestaurantTable table = tables.findById(tableId).orElseThrow(() -> new NotFoundException("Стіл не знайдено"));
        Optional<Bill> existing = bills.findByTableIdAndStatus(tableId, BillStatus.OPEN);
        if (existing.isPresent()) {
            return toDto(existing.get());
        }
        Shift shift = shifts.findFirstByStatus(ShiftStatus.OPEN).orElseThrow(
                () -> new BadRequestException("Касова зміна не відкрита. Попросіть адміністратора відкрити зміну"));

        Bill bill = new Bill();
        bill.setTable(table);
        bill.setUser(users.findById(waiter.id()).orElseThrow(() -> new NotFoundException("Працівника не знайдено")));
        bill.setShift(shift);
        bill.setOpenTime(LocalDateTime.now());
        bill.setStatus(BillStatus.OPEN);
        table.setStatus(TableStatus.OCCUPIED);
        Bill saved = bills.save(bill);
        audit.log(waiter, "BILL_OPENED", "Стіл " + table.getName());
        return toDto(saved);
    }

    public BillDTO get(UUID id) {
        return toDto(find(id));
    }

    // Список чеків за статусом (OPEN / PAID / CANCELLED) і необов'язковим періодом.
    // Офіціант бачить лише свої чеки, адміністратор усі.
    public List<BillDTO> list(UserDTO user, BillStatus status, LocalDate from, LocalDate to) {
        return bills.findByStatusOrderByOpenTimeDesc(status).stream()
                .filter(b -> user.role() != UserRole.WAITER || b.getUser().getId().equals(user.id()))
                .filter(b -> inRange(b, from, to))
                .map(this::toDto)
                .toList();
    }

    // Прив'язка клієнта до чека: знижка береться з його групи (clientId = null знімає клієнта)
    public BillDTO setClient(UUID billId, UUID clientId, UserDTO user) {
        Bill bill = find(billId);
        requireOpen(bill);
        if (clientId == null) {
            bill.setClient(null);
            bill.setDiscountPercent(BigDecimal.ZERO);
        } else {
            Client client = clients.findById(clientId).orElseThrow(() -> new NotFoundException("Клієнта не знайдено"));
            bill.setClient(client);
            bill.setDiscountPercent(client.getGroup() == null ? BigDecimal.ZERO : client.getGroup().getDiscountPercent());
        }
        audit.log(user, "BILL_CLIENT_SET", "Стіл " + bill.getTable().getName()
                + ", клієнт: " + (bill.getClient() == null ? "-" : bill.getClient().getFullName()));
        return toDto(bill);
    }

    // Оплата: рахуємо підсумок, закриваємо чек, списуємо інгредієнти, звільняємо стіл
    public BillDTO pay(UUID id, PayRequest req, UserDTO user) {
        if (req.paymentType() == null) {
            throw new BadRequestException("Оберіть тип оплати");
        }
        Bill bill = find(id);
        requireOpen(bill);

        BigDecimal subtotal = subtotal(bill);
        if (subtotal.signum() == 0) {
            throw new BadRequestException("У чеку немає позицій. Для закриття без оплати зверніться до адміністратора");
        }
        BigDecimal discount = percentOf(subtotal, nz(bill.getDiscountPercent()));
        BigDecimal certificate = nz(req.certificateAmount());
        if (certificate.signum() < 0) {
            throw new BadRequestException("Сума сертифіката не може бути від'ємною");
        }
        BigDecimal due = subtotal.subtract(discount).subtract(certificate).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal cash;
        BigDecimal card;
        switch (req.paymentType()) {
            case CASH -> {
                cash = due;
                card = BigDecimal.ZERO;
            }
            case CARD -> {
                cash = BigDecimal.ZERO;
                card = due;
            }
            default -> {
                cash = nz(req.cashAmount());
                card = nz(req.cardAmount());
                if (cash.add(card).compareTo(due) != 0) {
                    throw new BadRequestException("Сума готівки та картки має дорівнювати " + due);
                }
            }
        }

        // Автоматичне списання інгредієнтів за технологічними картами
        for (Order order : bill.getOrders()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                stock.writeOff(item.getMenuItem().getId(), item.getQuantity());
            }
        }

        bill.setPaymentType(req.paymentType());
        bill.setDiscountAmount(discount);
        bill.setCertificateAmount(certificate);
        bill.setCashAmount(cash);
        bill.setCardAmount(card);
        bill.setTotalAmount(due);
        bill.setCloseTime(LocalDateTime.now());
        bill.setStatus(BillStatus.PAID);
        bill.getTable().setStatus(TableStatus.FREE);
        audit.log(user, "BILL_PAID", "Стіл " + bill.getTable().getName() + ", сума " + due + ", " + req.paymentType());
        return toDto(bill);
    }

    // "Закрити без оплати" (лише адміністратор): усі замовлення скасовуються, склад не чіпаємо
    public BillDTO cancel(UUID id, UserDTO user) {
        Bill bill = find(id);
        requireOpen(bill);
        bill.getOrders().forEach(o -> o.setStatus(OrderStatus.CANCELLED));
        bill.setCloseTime(LocalDateTime.now());
        bill.setStatus(BillStatus.CANCELLED);
        bill.getTable().setStatus(TableStatus.FREE);
        audit.log(user, "BILL_CANCELLED", "Стіл " + bill.getTable().getName());
        return toDto(bill);
    }

    // ---------- допоміжні ----------

    private Bill find(UUID id) {
        return bills.findById(id).orElseThrow(() -> new NotFoundException("Чек не знайдено"));
    }

    private void requireOpen(Bill bill) {
        if (bill.getStatus() != BillStatus.OPEN) {
            throw new BadRequestException("Чек уже закритий");
        }
    }

    private boolean inRange(Bill bill, LocalDate from, LocalDate to) {
        LocalDateTime time = bill.getCloseTime() != null ? bill.getCloseTime() : bill.getOpenTime();
        return (from == null || !time.toLocalDate().isBefore(from))
                && (to == null || !time.toLocalDate().isAfter(to));
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // Зведені позиції чека: однакові страви з різних відправлень складаються, скасовані не враховуються
    private List<BillDTO.Line> lines(Bill bill) {
        Map<UUID, BillDTO.Line> lines = new LinkedHashMap<>();
        for (Order order : bill.getOrders()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                MenuItem menuItem = item.getMenuItem();
                int quantity = item.getQuantity();
                BigDecimal price = item.getPrice();
                BillDTO.Line line = new BillDTO.Line(menuItem.getId(), menuItem.getName(), quantity, price,
                        price.multiply(BigDecimal.valueOf(quantity)));
                lines.merge(menuItem.getId(), line, (a, b) -> {
                    int total = a.quantity() + b.quantity();
                    return new BillDTO.Line(a.menuItemId(), a.name(), total, a.price(),
                            a.price().multiply(BigDecimal.valueOf(total)));
                });
            }
        }
        return new ArrayList<>(lines.values());
    }

    private BigDecimal subtotal(Bill bill) {
        return lines(bill).stream().map(BillDTO.Line::sum).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BillDTO toDto(Bill bill) {
        List<BillDTO.Line> lines = lines(bill);
        BigDecimal subtotal = lines.stream().map(BillDTO.Line::sum).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal percent = nz(bill.getDiscountPercent());
        boolean paid = bill.getStatus() == BillStatus.PAID;

        BigDecimal discount = paid && bill.getDiscountAmount() != null
                ? bill.getDiscountAmount() : percentOf(subtotal, percent);
        BigDecimal certificate = nz(bill.getCertificateAmount());
        BigDecimal total = paid && bill.getTotalAmount() != null
                ? bill.getTotalAmount()
                : subtotal.subtract(discount).subtract(certificate).max(BigDecimal.ZERO);

        Client client = bill.getClient();
        return new BillDTO(bill.getId(), bill.getTable().getId(), bill.getTable().getName(),
                bill.getUser().getName(), bill.getShift() == null ? null : bill.getShift().getId(),
                client == null ? null : client.getId(), client == null ? null : client.getFullName(),
                bill.getOpenTime(), bill.getCloseTime(), bill.getPaymentType(), bill.getStatus(),
                subtotal, percent, discount, certificate, total,
                bill.getCashAmount(), bill.getCardAmount(), lines);
    }
}
