package PresantationLayer.DTO;

import PersistanceLayer.Models.Inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// difference < 0 - нестача, > 0 - надлишок; costDifference - те саме у грошах
public record InventoryDTO(UUID id, LocalDateTime dateTime, String user, String comment,
                           BigDecimal costDifference, List<Line> items) {

    public record Line(UUID ingredientId, String ingredientName, String unit, Double systemQuantity,
                       Double actualQuantity, Double difference, BigDecimal costDifference) {
    }

    public static InventoryDTO from(Inventory inv) {
        List<Line> lines = inv.getItems().stream().map(i -> {
            double diff = i.getActualQuantity() - i.getSystemQuantity();
            BigDecimal cost = i.getIngredient().getCostPerUnit().multiply(BigDecimal.valueOf(diff));
            return new Line(i.getIngredient().getId(), i.getIngredient().getName(), i.getIngredient().getUnit(),
                    i.getSystemQuantity(), i.getActualQuantity(), diff, cost);
        }).toList();
        BigDecimal total = lines.stream().map(Line::costDifference).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InventoryDTO(inv.getId(), inv.getDateTime(), inv.getUser().getName(), inv.getComment(),
                total, lines);
    }
}
