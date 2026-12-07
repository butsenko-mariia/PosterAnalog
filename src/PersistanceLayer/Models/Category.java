package PersistanceLayer.Models;

import PersistanceLayer.Enums.Destination;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String urlImage;

    // Визначає, на який екран потрапляють страви цієї категорії
    @Enumerated(EnumType.STRING)
    private Destination destination = Destination.KITCHEN;
}
