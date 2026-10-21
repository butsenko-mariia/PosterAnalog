package PersistanceLayer.Models;

import PersistanceLayer.Enums.OrderStatus;
import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name="orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="bill_id", nullable = false)
    private Bill bill;
    @Column(name = "date_time")
    private LocalDateTime dateTime;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="table_id",nullable = false)
    private Table table;
    private Map<MenuItem, Integer> menuItems = new HashMap<>();
    @Column(nullable = false)
    private String comment;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
}



