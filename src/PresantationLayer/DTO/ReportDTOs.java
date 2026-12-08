package PresantationLayer.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Усі звіти аналітичного модуля
public final class ReportDTOs {
    private ReportDTOs() {
    }

    public record DayRevenue(LocalDate date, int bills, BigDecimal revenue) {
    }

    public record RevenueReport(LocalDate from, LocalDate to, int billsCount, BigDecimal revenue,
                                BigDecimal averageBill, BigDecimal cash, BigDecimal card, List<DayRevenue> days) {
    }

    public record PopularDish(UUID menuItemId, String name, long quantity, BigDecimal revenue) {
    }

    // cost = собівартість проданих страв за технологічними картами
    public record ProfitReport(LocalDate from, LocalDate to, BigDecimal revenue, BigDecimal cost,
                               BigDecimal profit, BigDecimal marginPercent) {
    }
}
