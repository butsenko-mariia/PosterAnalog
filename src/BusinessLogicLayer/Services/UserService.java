package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Models.User;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.Requests.UserRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public List<UserDTO> getAll() {
        return users.findAll().stream().map(UserDTO::from).toList();
    }

    public UserDTO create(UserRequest req, UserDTO actor) {
        if (req.pin() == null || req.pin().isBlank()) {
            throw new BadRequestException("PIN-код обов'язковий");
        }
        User user = new User();
        apply(user, req);
        User saved = users.save(user);
        audit.log(actor, "USER_CREATED", saved.getName() + " (" + saved.getRole() + ")");
        return UserDTO.from(saved);
    }

    public UserDTO update(UUID id, UserRequest req, UserDTO actor) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("Працівника не знайдено"));
        apply(user, req);
        audit.log(actor, "USER_UPDATED", user.getName() + " (" + user.getRole() + ")");
        return UserDTO.from(user);
    }

    public void delete(UUID id, UserDTO actor) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("Працівника не знайдено"));
        if (actor != null && id.equals(actor.id())) {
            throw new BadRequestException("Не можна видалити власний обліковий запис");
        }
        users.delete(user);
        audit.log(actor, "USER_DELETED", user.getName());
    }

    private void apply(User user, UserRequest req) {
        if (req.name() == null || req.name().isBlank() || req.role() == null) {
            throw new BadRequestException("Вкажіть ім'я та роль");
        }
        user.setName(req.name());
        user.setRole(req.role());
        // PIN змінюємо лише якщо його передали (при редагуванні можна не вказувати)
        if (req.pin() != null && !req.pin().isBlank()) {
            for (User other : users.findAll()) {
                boolean sameUser = other.getId() != null && other.getId().equals(user.getId());
                if (!sameUser && encoder.matches(req.pin(), other.getPassword())) {
                    throw new BadRequestException("Такий PIN-код вже використовується");
                }
            }
            user.setPassword(encoder.encode(req.pin()));
        }
    }
}
