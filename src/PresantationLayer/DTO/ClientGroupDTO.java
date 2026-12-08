package PresantationLayer.DTO;

import PersistanceLayer.Models.ClientGroup;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientGroupDTO(UUID id, String name, BigDecimal discountPercent) {
    public static ClientGroupDTO from(ClientGroup g) {
        return new ClientGroupDTO(g.getId(), g.getName(), g.getDiscountPercent());
    }
}
