package PersistanceLayer.Models;

import PersistanceLayer.Enums.UserRole;
import jakarta.persistence.Entity;
import lombok.*;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name="users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
}
