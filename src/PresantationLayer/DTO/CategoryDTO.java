package PresantationLayer.DTO;

import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Models.Category;

import java.util.UUID;

public record CategoryDTO(UUID id, String name, String urlImage, Destination destination) {
    public static CategoryDTO from(Category c) {
        return new CategoryDTO(c.getId(), c.getName(), c.getUrlImage(), c.getDestination());
    }
}
