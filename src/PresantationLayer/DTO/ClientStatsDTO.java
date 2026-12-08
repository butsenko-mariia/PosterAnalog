package PresantationLayer.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// Кнопка "View statistic" на екрані клієнта
public record ClientStatsDTO(UUID clientId, int visits, BigDecimal totalSpent,
                             BigDecimal averageBill, LocalDateTime lastVisit) {
}
