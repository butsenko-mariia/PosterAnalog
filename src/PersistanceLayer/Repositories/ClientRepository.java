package PersistanceLayer.Repositories;

import PersistanceLayer.Models.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {
    List<Client> findByFullNameContainingIgnoreCaseOrPhoneContaining(String fullName, String phone);

    boolean existsByPhone(String phone);
}
