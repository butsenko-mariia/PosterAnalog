package PersistanceLayer.Models;

import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.PaymentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bills")
@Getter @Setter @NoArgsConstructor
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    private RestaurantTable table;

    // Офіціант, який обслуговує чек
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // Касова зміна, у якій відкрито чек
    @ManyToOne
    @JoinColumn(name = "shift_id")
    private Shift shift;

    // Клієнт (необов'язково) та знижка його групи
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    private LocalDateTime openTime;
    private LocalDateTime closeTime;

    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;

    @Enumerated(EnumType.STRING)
    private BillStatus status = BillStatus.OPEN;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    // Заповнюється під час оплати
    @Column(precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal certificateAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal cashAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal cardAmount;

    // Підсумок до сплати (після знижки та сертифіката)
    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "bill")
    private List<Order> orders = new ArrayList<>();
}
