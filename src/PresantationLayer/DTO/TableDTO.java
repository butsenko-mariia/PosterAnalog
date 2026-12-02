package PresantationLayer.DTO;

import PersistanceLayer.Enums.TableStatus;
import PersistanceLayer.Models.RestaurantTable;

import java.util.UUID;

public record TableDTO(UUID id, String name, String hall, Double xCoordinate, Double yCoordinate, TableStatus status) {
    public static TableDTO from(RestaurantTable t) {
        return new TableDTO(t.getId(), t.getName(), t.getHall(), t.getXCoordinate(), t.getYCoordinate(), t.getStatus());
    }
}
