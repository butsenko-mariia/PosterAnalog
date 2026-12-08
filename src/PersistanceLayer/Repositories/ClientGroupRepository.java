package PersistanceLayer.Repositories;

import PersistanceLayer.Models.ClientGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientGroupRepository extends JpaRepository<ClientGroup, UUID> {
    Optional<ClientGroup> findByName(String name);
}
