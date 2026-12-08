package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.BillService;
import BusinessLogicLayer.Services.OrderService;
import PersistanceLayer.Enums.BillStatus;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.BillDTO;
import PresantationLayer.DTO.OrderDTO;
import PresantationLayer.DTO.Requests.CreateOrderRequest;
import PresantationLayer.DTO.Requests.OpenBillRequest;
import PresantationLayer.DTO.Requests.PayRequest;
import PresantationLayer.DTO.Requests.SetClientRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bills")
@RequireRole({UserRole.WAITER, UserRole.ADMIN})
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;
    private final OrderService orderService;

    // Відкрити чек на стіл (обслуговуючий = той, хто увійшов)
    @PostMapping
    public BillDTO open(@RequestBody OpenBillRequest request, @RequestAttribute("currentUser") UserDTO user) {
        return billService.open(request.tableId(), user);
    }

    // GET /api/bills?status=OPEN | PAID | CANCELLED&from=2026-12-01&to=2026-12-31 (архів чеків)
    @GetMapping
    public List<BillDTO> list(@RequestParam(defaultValue = "OPEN") BillStatus status,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                              @RequestAttribute("currentUser") UserDTO user) {
        return billService.list(user, status, from, to);
    }

    @GetMapping("/{id}")
    public BillDTO get(@PathVariable UUID id) {
        return billService.get(id);
    }

    @GetMapping("/{id}/orders")
    public List<OrderDTO> getOrders(@PathVariable UUID id) {
        return orderService.getByBill(id);
    }

    // "Відправити на кухню/бар"
    @PostMapping("/{id}/orders")
    public List<OrderDTO> sendOrder(@PathVariable UUID id, @RequestBody CreateOrderRequest request,
                                    @RequestAttribute("currentUser") UserDTO user) {
        return orderService.createOrders(id, request, user);
    }

    // Вкладка Client: прив'язати клієнта (clientId = null знімає клієнта)
    @PutMapping("/{id}/client")
    public BillDTO setClient(@PathVariable UUID id, @RequestBody SetClientRequest request,
                             @RequestAttribute("currentUser") UserDTO user) {
        return billService.setClient(id, request.clientId(), user);
    }

    @PostMapping("/{id}/pay")
    public BillDTO pay(@PathVariable UUID id, @RequestBody PayRequest request,
                       @RequestAttribute("currentUser") UserDTO user) {
        return billService.pay(id, request, user);
    }

    @PostMapping("/{id}/cancel")
    @RequireRole(UserRole.ADMIN)
    public BillDTO cancel(@PathVariable UUID id, @RequestAttribute("currentUser") UserDTO user) {
        return billService.cancel(id, user);
    }
}
