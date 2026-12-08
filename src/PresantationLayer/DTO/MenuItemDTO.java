package PresantationLayer.DTO;

import PersistanceLayer.Models.MenuItem;

import java.math.BigDecimal;
import java.util.UUID;

// enabled = ручний стоп-лист; inStock = чи вистачає інгредієнтів на порцію (лише для читання)
public record MenuItemDTO(UUID id, UUID categoryId, String name, String urlImage, Double weight,
                          BigDecimal price, String description, Integer cookingTimeMinutes,
                          Boolean enabled, Boolean inStock) {
    public static MenuItemDTO from(MenuItem m, boolean inStock) {
        return new MenuItemDTO(m.getId(), m.getCategory().getId(), m.getName(), m.getUrlImage(), m.getWeight(),
                m.getPrice(), m.getDescription(), m.getCookingTimeMinutes(), m.getEnabled(), inStock);
    }
}
