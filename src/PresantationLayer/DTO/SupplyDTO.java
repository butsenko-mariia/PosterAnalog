package PresantationLayer.DTO;

import PersistanceLayer.Models.Supply;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SupplyDTO(UUID id, String supplier, LocalDateTime dateTime, String user, String comment,
                        BigDecimal total, List<Line> items) {

    public record Line(UUID ingredientId, String ingredientName, String unit, Double quantity,
                       BigDecimal pricePerUnit, BigDecimal sum) {
    }

    public static SupplyDTO from(Supply s) {
        List<Line> lines = s.getItems().stream().map(i -> new Line(
                i.getIngredient().getId(), i.getIngredient().getName(), i.getIngredient().getUnit(),
                i.getQuantity(), i.getPricePerUnit(),
                i.getPricePerUnit().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
        BigDecimal total = lines.stream().map(Line::sum).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SupplyDTO(s.getId(), s.getSupplier(), s.getDateTime(), s.getUser().getName(),
                s.getComment(), total, lines);
    }
}
