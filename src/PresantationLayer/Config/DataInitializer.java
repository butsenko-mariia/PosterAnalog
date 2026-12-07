package PresantationLayer.Config;

import PersistanceLayer.Enums.UserRole;
import PersistanceLayer.Models.User;
import PersistanceLayer.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Тестові користувачі, щоб було з чого увійти. ПРИБЕРИ перед здачею/деплоєм.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        create("Адміністратор", "0000", UserRole.ADMIN);
        create("Офіціант", "1111", UserRole.WAITER);
        create("Кухар", "2222", UserRole.COOK);
        create("Бармен", "3333", UserRole.BARTENDER);
    }

    private void create(String name, String pin, UserRole role) {
        User u = new User();
        u.setName(name);
        u.setPassword(encoder.encode(pin));
        u.setRole(role);
        users.save(u);
    }
}
