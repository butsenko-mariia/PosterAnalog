package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Models.Bill;
import PersistanceLayer.Models.Client;
import PersistanceLayer.Models.ClientGroup;
import PersistanceLayer.Repositories.BillRepository;
import PersistanceLayer.Repositories.ClientGroupRepository;
import PersistanceLayer.Repositories.ClientRepository;
import PresantationLayer.DTO.ClientDTO;
import PresantationLayer.DTO.ClientGroupDTO;
import PresantationLayer.DTO.ClientStatsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientService {

    private static final String DEFAULT_GROUP = "New client";

    private final ClientRepository clients;
    private final ClientGroupRepository groups;
    private final BillRepository bills;

    // ---------- Групи клієнтів (знижки) ----------

    public List<ClientGroupDTO> getGroups() {
        return groups.findAll().stream().map(ClientGroupDTO::from).toList();
    }

    public ClientGroupDTO createGroup(ClientGroupDTO dto) {
        ClientGroup group = new ClientGroup();
        applyGroup(group, dto);
        return ClientGroupDTO.from(groups.save(group));
    }

    public ClientGroupDTO updateGroup(UUID id, ClientGroupDTO dto) {
        ClientGroup group = groups.findById(id).orElseThrow(() -> new NotFoundException("Групу не знайдено"));
        applyGroup(group, dto);
        return ClientGroupDTO.from(group);
    }

    public void deleteGroup(UUID id) {
        ClientGroup group = groups.findById(id).orElseThrow(() -> new NotFoundException("Групу не знайдено"));
        groups.delete(group);
    }

    private void applyGroup(ClientGroup group, ClientGroupDTO dto) {
        BigDecimal percent = dto.discountPercent() == null ? BigDecimal.ZERO : dto.discountPercent();
        if (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BadRequestException("Знижка має бути від 0 до 100%");
        }
        group.setName(dto.name());
        group.setDiscountPercent(percent);
    }

    // Група за замовчуванням ("New client", 0%) створюється автоматично при першому використанні
    private ClientGroup defaultGroup() {
        return groups.findByName(DEFAULT_GROUP).orElseGet(() -> {
            ClientGroup group = new ClientGroup();
            group.setName(DEFAULT_GROUP);
            group.setDiscountPercent(BigDecimal.ZERO);
            return groups.save(group);
        });
    }

    // ---------- Клієнти ----------

    // Пошук за ПІБ або телефоном; без параметра повертає всіх
    public List<ClientDTO> search(String text) {
        List<Client> result = (text == null || text.isBlank())
                ? clients.findAll()
                : clients.findByFullNameContainingIgnoreCaseOrPhoneContaining(text, text);
        return result.stream().map(ClientDTO::from).toList();
    }

    public ClientDTO get(UUID id) {
        return ClientDTO.from(find(id));
    }

    public ClientDTO create(ClientDTO dto) {
        if (dto.phone() == null || dto.phone().isBlank()) {
            throw new BadRequestException("Вкажіть номер телефону");
        }
        if (clients.existsByPhone(dto.phone())) {
            throw new BadRequestException("Клієнт з таким телефоном уже існує");
        }
        Client client = new Client();
        apply(client, dto);
        return ClientDTO.from(clients.save(client));
    }

    public ClientDTO update(UUID id, ClientDTO dto) {
        Client client = find(id);
        if (dto.phone() != null && !dto.phone().equals(client.getPhone()) && clients.existsByPhone(dto.phone())) {
            throw new BadRequestException("Клієнт з таким телефоном уже існує");
        }
        apply(client, dto);
        return ClientDTO.from(client);
    }

    public void delete(UUID id) {
        clients.delete(find(id));
    }

    // Статистика відвідувань за оплаченими чеками
    public ClientStatsDTO statistics(UUID id) {
        find(id);
        List<Bill> paid = bills.findByClientIdAndStatus(id, BillStatus.PAID);
        BigDecimal total = paid.stream().map(Bill::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = paid.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(paid.size()), 2, RoundingMode.HALF_UP);
        LocalDateTime last = paid.stream().map(Bill::getCloseTime).max(Comparator.naturalOrder()).orElse(null);
        return new ClientStatsDTO(id, paid.size(), total, average, last);
    }

    private Client find(UUID id) {
        return clients.findById(id).orElseThrow(() -> new NotFoundException("Клієнта не знайдено"));
    }

    private void apply(Client client, ClientDTO dto) {
        if (dto.fullName() == null || dto.fullName().isBlank()) {
            throw new BadRequestException("Вкажіть ПІБ клієнта");
        }
        client.setFullName(dto.fullName());
        client.setPhone(dto.phone());
        client.setEmail(dto.email());
        client.setBirthday(dto.birthday());
        client.setGender(dto.gender());
        if (dto.groupId() != null) {
            client.setGroup(groups.findById(dto.groupId())
                    .orElseThrow(() -> new NotFoundException("Групу не знайдено")));
        } else if (client.getGroup() == null) {
            client.setGroup(defaultGroup());
        }
    }
}
