package karypov.dolotbek.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Стоит перед проверкой пароля: если IP заблокирован, пароль даже не проверяется
public class LoginBlockFilter extends OncePerRequestFilter {

    private final LoginAttemptService attemptService;

    public LoginBlockFilter(LoginAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        boolean isLoginPost = "POST".equals(request.getMethod())
                && request.getRequestURI().endsWith("/login");

        if (isLoginPost && attemptService.isBlocked(request.getRemoteAddr())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        chain.doFilter(request, response);
    }
}