package PresantationLayer.DTO;

import PersistanceLayer.Enums.Gender;
import PersistanceLayer.Models.Client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

// groupId можна не вказувати: тоді призначається група "New client" (0%)
public record ClientDTO(UUID id, String fullName, String phone, String email, LocalDate birthday,
                        Gender gender, UUID groupId, String groupName, BigDecimal discountPercent) {
    public static ClientDTO from(Client c) {
        return new ClientDTO(c.getId(), c.getFullName(), c.getPhone(), c.getEmail(), c.getBirthday(), c.getGender(),
                c.getGroup() == null ? null : c.getGroup().getId(),
                c.getGroup() == null ? null : c.getGroup().getName(),
                c.getGroup() == null ? BigDecimal.ZERO : c.getGroup().getDiscountPercent());
    }
}
