package PersistanceLayer.Models;

import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name="ingredients")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(name="amount_in_stock")
    private Double amountInStock;
    @Column(name="url_image")
    private String urlImage;
}
