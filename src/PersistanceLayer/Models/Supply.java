package PersistanceLayer.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Прибуткова накладна
@Entity
@Table(name = "supplies")
@Getter @Setter @NoArgsConstructor
public class Supply {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String supplier;
    private LocalDateTime dateTime;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @OneToMany(mappedBy = "supply", cascade = CascadeType.ALL)
    private List<SupplyItem> items = new ArrayList<>();
}
