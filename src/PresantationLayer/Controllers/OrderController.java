package PresantationLayer.Controllers;

import BusinessLogicLayer.Exceptions.BadRequestException;
import BusinessLogicLayer.Services.OrderService;
import PersistanceLayer.Enums.Destination;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.OrderDTO;
import PresantationLayer.DTO.Requests.StatusRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Екран кухаря/бармена: GET /api/kds/kitchen | bar | hookah
    @GetMapping("/kds/{destination}")
    @RequireRole({UserRole.COOK, UserRole.BARTENDER, UserRole.ADMIN})
    public List<OrderDTO> queue(@PathVariable String destination) {
        try {
            return orderService.getQueue(Destination.valueOf(destination.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Невідоме призначення: " + destination);
        }
    }

    // Зміна статусу приготування (NEW -> COOKING -> READY)
    @PatchMapping("/orders/{id}/status")
    @RequireRole({UserRole.COOK, UserRole.BARTENDER, UserRole.ADMIN})
    public OrderDTO changeStatus(@PathVariable UUID id, @RequestBody StatusRequest request) {
        return orderService.changeStatus(id, request.status());
    }

    // Скасувати відправлене замовлення може лише адміністратор
    @PostMapping("/orders/{id}/cancel")
    @RequireRole(UserRole.ADMIN)
    public OrderDTO cancel(@PathVariable UUID id, @RequestAttribute("currentUser") UserDTO user) {
        return orderService.cancel(id, user);
    }
}
