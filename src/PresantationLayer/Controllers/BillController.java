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
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    // GET /api/bills?status=OPEN (відкриті) або ?status=PAID (архів)
    @GetMapping
    public List<BillDTO> getByStatus(@RequestParam(defaultValue = "OPEN") BillStatus status) {
        return billService.getByStatus(status);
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
    public List<OrderDTO> sendOrder(@PathVariable UUID id, @RequestBody CreateOrderRequest request) {
        return orderService.createOrders(id, request);
    }

    @PostMapping("/{id}/pay")
    public BillDTO pay(@PathVariable UUID id, @RequestBody PayRequest request) {
        return billService.pay(id, request.paymentType());
    }

    @PostMapping("/{id}/cancel")
    @RequireRole(UserRole.ADMIN)
    public BillDTO cancel(@PathVariable UUID id) {
        return billService.cancel(id);
    }
}
