package PresantationLayer.Config;

import BusinessLogicLayer.Exceptions.ForbiddenException;
import BusinessLogicLayer.Exceptions.UnauthorizedException;
import BusinessLogicLayer.Services.AuthService;
import PresantationLayer.DTO.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

// Перевіряє токен у заголовку Authorization: Bearer ... та роль із @RequireRole
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true; // наприклад, CORS preflight
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException("Потрібна авторизація");
        }
        UserDTO user = authService.getSession(header.substring(7));
        if (user == null) {
            throw new UnauthorizedException("Сесія недійсна, увійдіть знову");
        }

        RequireRole rule = method.getMethodAnnotation(RequireRole.class);
        if (rule == null) {
            rule = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (rule != null && !Arrays.asList(rule.value()).contains(user.role())) {
            throw new ForbiddenException("Недостатньо прав для цієї дії");
        }

        request.setAttribute("currentUser", user);
        return true;
    }
}
