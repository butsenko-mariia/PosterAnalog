import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Клас лежить поза пакетами, тому явно вказуємо, де шукати компоненти, сутності та репозиторії
@SpringBootApplication(scanBasePackages = {"BusinessLogicLayer", "PersistanceLayer", "PresantationLayer"})
@EntityScan("PersistanceLayer.Models")
@EnableJpaRepositories("PersistanceLayer.Repositories")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
