package PersistanceLayer.Models;

import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.util.*;

@Entity
@Table(name="recipes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="menu_item_id", nullable = false)
    private MenuItem menuItem;
    private Map<Ingredient, Double> ingridients = new HashMap<>();
   @Column(name="url_image")
    private String urlImage;
}
