package PresantationLayer.DTO;

import PersistanceLayer.Models.MenuItem;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemDTO(UUID id, UUID categoryId, String name, String urlImage,
                          Double weight, BigDecimal price, String description) {
    public static MenuItemDTO from(MenuItem m) {
        return new MenuItemDTO(m.getId(), m.getCategory().getId(), m.getName(), m.getUrlImage(),
                m.getWeight(), m.getPrice(), m.getDescription());
    }
}
