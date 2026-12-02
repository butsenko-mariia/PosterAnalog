package PresantationLayer.DTO;

import PersistanceLayer.Enums.UserRole;
import PersistanceLayer.Models.User;

import java.util.UUID;

public record UserDTO(UUID id, String name, UserRole role) {
    public static UserDTO from(User u) {
        return new UserDTO(u.getId(), u.getName(), u.getRole());
    }
}
