package PersistanceLayer.Models;

import PersistanceLayer.Enums.TableStatus;
import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name="restaurant_tables")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantTable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(name="x_coordinate", nullable = false)
    private Double xCoordinate;
    @Column(name="y_coordinate", nullable = false)
    private Double yCoordinate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableStatus status;
}
