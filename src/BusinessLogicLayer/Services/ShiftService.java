package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.ShiftStatus;
import PersistanceLayer.Models.Bill;
import PersistanceLayer.Models.Shift;
import PersistanceLayer.Models.User;
import PersistanceLayer.Repositories.BillRepository;
import PersistanceLayer.Repositories.ShiftRepository;
import PersistanceLayer.Repositories.UserRepository;
import PresantationLayer.DTO.ShiftDTO;
import PresantationLayer.DTO.UserDTO;
import PresantationLayer.DTO.ZReportDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Service
@Transactional
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shifts;
    private final BillRepository bills;
    private final UserRepository users;
    private final AuditService audit;

    public ShiftDTO open(UserDTO admin, BigDecimal openingCash) {
        if (shifts.findFirstByStatus(ShiftStatus.OPEN).isPresent()) {
            throw new BadRequestException("Касова зміна вже відкрита");
        }
        Shift shift = new Shift();
        shift.setOpenedBy(findUser(admin));
        shift.setOpenTime(LocalDateTime.now());
        shift.setOpeningCash(openingCash == null ? BigDecimal.ZERO : openingCash);
        shift.setStatus(ShiftStatus.OPEN);
        Shift saved = shifts.save(shift);
        audit.log(admin, "SHIFT_OPENED", "Готівка в касі: " + saved.getOpeningCash());
        return ShiftDTO.from(saved);
    }

    // Закриття зміни повертає внутрішній Z-звіт
    public ZReportDTO close(UserDTO admin) {
        Shift shift = shifts.findFirstByStatus(ShiftStatus.OPEN)
                .orElseThrow(() -> new BadRequestException("Немає відкритої касової зміни"));
        if (bills.existsByStatus(BillStatus.OPEN)) {
            throw new BadRequestException("Є незакриті чеки. Закрийте або скасуйте їх перед закриттям зміни");
        }
        shift.setClosedBy(findUser(admin));
        shift.setCloseTime(LocalDateTime.now());
        shift.setStatus(ShiftStatus.CLOSED);
        ZReportDTO report = buildReport(shift);
        audit.log(admin, "SHIFT_CLOSED", "Виторг: " + report.revenue());
        return report;
    }

    public Optional<ShiftDTO> current() {
        return shifts.findFirstByStatus(ShiftStatus.OPEN).map(ShiftDTO::from);
    }

    public List<ShiftDTO> list() {
        return shifts.findAllByOrderByOpenTimeDesc().stream().map(ShiftDTO::from).toList();
    }

    public ZReportDTO report(UUID shiftId) {
        Shift shift = shifts.findById(shiftId).orElseThrow(() -> new NotFoundException("Зміну не знайдено"));
        return buildReport(shift);
    }

    private ZReportDTO buildReport(Shift shift) {
        List<Bill> all = bills.findByShiftId(shift.getId());
        List<Bill> paid = all.stream().filter(b -> b.getStatus() == BillStatus.PAID).toList();
        int cancelled = (int) all.stream().filter(b -> b.getStatus() == BillStatus.CANCELLED).count();

        BigDecimal revenue = sum(paid, Bill::getTotalAmount);
        BigDecimal cash = sum(paid, Bill::getCashAmount);
        BigDecimal card = sum(paid, Bill::getCardAmount);
        BigDecimal discounts = sum(paid, Bill::getDiscountAmount);
        BigDecimal certificates = sum(paid, Bill::getCertificateAmount);

        return new ZReportDTO(shift.getId(), shift.getOpenTime(), shift.getCloseTime(),
                shift.getOpenedBy().getName(),
                shift.getClosedBy() == null ? null : shift.getClosedBy().getName(),
                shift.getOpeningCash(), paid.size(), cancelled,
                revenue, cash, card, discounts, certificates, shift.getOpeningCash().add(cash));
    }

    private BigDecimal sum(List<Bill> list, Function<Bill, BigDecimal> getter) {
        return list.stream().map(getter).filter(v -> v != null).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private User findUser(UserDTO dto) {
        return users.findById(dto.id()).orElseThrow(() -> new NotFoundException("Працівника не знайдено"));
    }
}
