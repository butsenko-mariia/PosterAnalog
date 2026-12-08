package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.UserService;
import PersistanceLayer.Enums.UserRole;
import PresantationLayer.Config.RequireRole;
import PresantationLayer.DTO.Requests.UserRequest;
import PresantationLayer.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequireRole(UserRole.ADMIN)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserDTO> getAll() {
        return userService.getAll();
    }

    @PostMapping
    public UserDTO create(@RequestBody UserRequest request, @RequestAttribute("currentUser") UserDTO actor) {
        return userService.create(request, actor);
    }

    @PutMapping("/{id}")
    public UserDTO update(@PathVariable UUID id, @RequestBody UserRequest request,
                          @RequestAttribute("currentUser") UserDTO actor) {
        return userService.update(id, request, actor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @RequestAttribute("currentUser") UserDTO actor) {
        userService.delete(id, actor);
    }
}
