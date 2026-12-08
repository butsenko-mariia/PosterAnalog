package BusinessLogicLayer.Services;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.OrderStatus;
import PersistanceLayer.Models.Bill;
import PersistanceLayer.Models.Order;
import PersistanceLayer.Models.OrderItem;
import PersistanceLayer.Repositories.BillRepository;
import PresantationLayer.DTO.ReportDTOs.DayRevenue;
import PresantationLayer.DTO.ReportDTOs.PopularDish;
import PresantationLayer.DTO.ReportDTOs.ProfitReport;
import PresantationLayer.DTO.ReportDTOs.RevenueReport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

// Аналітичний модуль. Дані беруться з оплачених чеків за період [from; to] включно.
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReportService {

    private final BillRepository bills;
    private final StockService stock;

    // Звіт з виторгу + розбивка по днях
    public RevenueReport revenue(LocalDate from, LocalDate to) {
        List<Bill> paid = paidBills(from, to);
        BigDecimal revenue = sum(paid, Bill::getTotalAmount);
        BigDecimal average = paid.isEmpty()
                ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(paid.size()), 2, RoundingMode.HALF_UP);

        Map<LocalDate, List<Bill>> byDay = new TreeMap<>();
        for (Bill bill : paid) {
            byDay.computeIfAbsent(bill.getCloseTime().toLocalDate(), d -> new ArrayList<>()).add(bill);
        }
        List<DayRevenue> days = byDay.entrySet().stream()
                .map(e -> new DayRevenue(e.getKey(), e.getValue().size(), sum(e.getValue(), Bill::getTotalAmount)))
                .toList();

        return new RevenueReport(from, to, paid.size(), revenue, average,
                sum(paid, Bill::getCashAmount), sum(paid, Bill::getCardAmount), days);
    }

    // Аналіз популярності страв (Топ-N за кількістю порцій)
    public List<PopularDish> popular(LocalDate from, LocalDate to, int limit) {
        Map<UUID, PopularDish> map = new HashMap<>();
        for (Bill bill : paidBills(from, to)) {
            for (Order order : bill.getOrders()) {
                if (order.getStatus() == OrderStatus.CANCELLED) {
                    continue;
                }
                for (OrderItem item : order.getItems()) {
                    UUID id = item.getMenuItem().getId();
                    PopularDish dish = new PopularDish(id, item.getMenuItem().getName(), item.getQuantity(),
                            item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    map.merge(id, dish, (a, b) -> new PopularDish(a.menuItemId(), a.name(),
                            a.quantity() + b.quantity(), a.revenue().add(b.revenue())));
                }
            }
        }
        return map.values().stream()
                .sorted(Comparator.comparingLong(PopularDish::quantity).reversed())
                .limit(limit)
                .toList();
    }

    // Прибуток = виторг - собівартість проданих страв (за технологічними картами)
    public ProfitReport profit(LocalDate from, LocalDate to) {
        List<Bill> paid = paidBills(from, to);
        BigDecimal revenue = sum(paid, Bill::getTotalAmount);

        Map<UUID, BigDecimal> unitCosts = new HashMap<>();
        BigDecimal cost = BigDecimal.ZERO;
        for (Bill bill : paid) {
            for (Order order : bill.getOrders()) {
                if (order.getStatus() == OrderStatus.CANCELLED) {
                    continue;
                }
                for (OrderItem item : order.getItems()) {
                    BigDecimal unit = unitCosts.computeIfAbsent(item.getMenuItem().getId(), stock::unitCost);
                    cost = cost.add(unit.multiply(BigDecimal.valueOf(item.getQuantity())));
                }
            }
        }
        BigDecimal profit = revenue.subtract(cost);
        BigDecimal margin = revenue.signum() == 0
                ? BigDecimal.ZERO
                : profit.multiply(BigDecimal.valueOf(100)).divide(revenue, 2, RoundingMode.HALF_UP);
        return new ProfitReport(from, to, revenue, cost.setScale(2, RoundingMode.HALF_UP),
                profit.setScale(2, RoundingMode.HALF_UP), margin);
    }

    private List<Bill> paidBills(LocalDate from, LocalDate to) {
        return bills.findByStatusAndCloseTimeBetween(BillStatus.PAID,
                from.atStartOfDay(), to.plusDays(1).atStartOfDay().minusNanos(1));
    }

    private BigDecimal sum(List<Bill> list, Function<Bill, BigDecimal> getter) {
        return list.stream().map(getter).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
