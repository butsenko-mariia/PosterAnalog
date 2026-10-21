package PersistanceLayer.Models;

import PersistanceLayer.Enums.PaymentType;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;


@Entity
@Table(name="bills")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private List<Order> orders = new ArrayList<>();
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="table_id", nullable = false)
    private Table table;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id", nullable = false)
    private User user;
    @Column(name="open_time", nullable = false)
    private LocalDateTime openTime;
    @Column(name="close_time")
    private LocalDateTime closeTime;
    @Enumerated(EnumType.STRING)
    @Column(name="payment_type", nullable = false)
    private PaymentType paymentType;
}