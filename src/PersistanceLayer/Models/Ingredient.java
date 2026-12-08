package PersistanceLayer.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ingredients")
@Getter @Setter @NoArgsConstructor
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    // Одиниця виміру: г, мл, шт
    private String unit = "г";

    private Double amountInStock = 0.0;

    // Мінімальний запас: нижче цього значення інгредієнт вважається критичним
    private Double minStock = 0.0;

    // Собівартість за одиницю (для звіту про прибутки); оновлюється при надходженні товару
    @Column(precision = 12, scale = 4)
    private BigDecimal costPerUnit = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String urlImage;
}
