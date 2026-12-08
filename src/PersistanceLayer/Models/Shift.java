package PersistanceLayer.Models;

import PersistanceLayer.Enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// Касова зміна. Чеки можна відкривати лише поки зміна відкрита.
@Entity
@Table(name = "shifts")
@Getter @Setter @NoArgsConstructor
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "opened_by")
    private User openedBy;

    @ManyToOne
    @JoinColumn(name = "closed_by")
    private User closedBy;

    private LocalDateTime openTime;
    private LocalDateTime closeTime;

    // Готівка в касі на початок зміни
    @Column(precision = 10, scale = 2)
    private BigDecimal openingCash = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private ShiftStatus status = ShiftStatus.OPEN;
}
