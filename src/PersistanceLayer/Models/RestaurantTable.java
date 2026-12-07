package PersistanceLayer.Models;

import PersistanceLayer.Enums.TableStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "restaurant_tables")
@Getter @Setter @NoArgsConstructor
public class RestaurantTable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    // Назва залу: "Main hall", "Second floor", "Terrace" (вкладки на плані залу)
    private String hall;

    private Double xCoordinate;
    private Double yCoordinate;

    @Enumerated(EnumType.STRING)
    private TableStatus status = TableStatus.FREE;
}
