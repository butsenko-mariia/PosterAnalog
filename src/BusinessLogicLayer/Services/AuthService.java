package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.UnauthorizedException;
import PersistanceLayer.Models.User;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.Requests.LoginResponse;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    // Найпростіші сесії в пам'яті: токен -> користувач. Після перезапуску сервера треба входити знову.
    private final Map<String, UserDTO> sessions = new ConcurrentHashMap<>();

    public LoginResponse login(String pin) {
        if (pin == null || pin.isBlank()) {
            throw new UnauthorizedException("Введіть PIN-код");
        }
        // BCrypt-хеш з сіллю не можна знайти запитом, тому перебираємо працівників (їх небагато)
        for (User user : users.findAll()) {
            if (encoder.matches(pin, user.getPassword())) {
                String token = UUID.randomUUID().toString();
                UserDTO dto = UserDTO.from(user);
                sessions.put(token, dto);
                return new LoginResponse(token, dto);
            }
        }
        throw new UnauthorizedException("Невірний PIN-код");
    }

    public UserDTO getSession(String token) {
        return sessions.get(token);
    }
}
