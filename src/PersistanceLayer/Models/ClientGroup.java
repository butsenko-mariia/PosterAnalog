package PersistanceLayer.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

// Група клієнтів зі знижкою: "New client" 0%, "Regular" 5% тощо
@Entity
@Table(name = "client_groups")
@Getter @Setter @NoArgsConstructor
public class ClientGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;
}
