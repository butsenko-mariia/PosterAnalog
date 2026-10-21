package PersistanceLayer.Models;

import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="menu_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="category_id",nullable = false)
    private Category category;
    @Column(name="url_image")
    private String urlImage;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="recipe_id",nullable = false)
    private Recipe recipe;
    @Column(nullable = false)
    private Double weight;
    @Column(nullable = false)
    private BigDecimal price;
    @Column(nullable = false)
    private String description;
}
