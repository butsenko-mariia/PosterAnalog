package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.ReportService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.ReportDTOs.PopularDish;
import PresantationLayer.DTO.ReportDTOs.ProfitReport;
import PresantationLayer.DTO.ReportDTOs.RevenueReport;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Параметри from і to у форматі 2026-12-31; якщо не вказані, береться сьогодні
@RestController
@RequestMapping("/api/reports")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/revenue")
    public RevenueReport revenue(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.revenue(orToday(from), orToday(to));
    }

    @GetMapping("/popular")
    public List<PopularDish> popular(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                     @RequestParam(defaultValue = "10") int limit) {
        return reportService.popular(orToday(from), orToday(to), limit);
    }

    @GetMapping("/profit")
    public ProfitReport profit(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.profit(orToday(from), orToday(to));
    }

    private LocalDate orToday(LocalDate date) {
        return date == null ? LocalDate.now() : date;
    }
}
