package PresantationLayer.Controllers;

import BusinessLogicLayer.Services.AuthService;
import PresantationLayer.DTO.Requests.LoginRequest;
import PresantationLayer.DTO.Requests.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request.pin());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader("Authorization") String header) {
        authService.logout(header.replace("Bearer ", ""));
    }
}
