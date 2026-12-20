package karypov.dolotbek.demo.controller;

import jakarta.servlet.http.HttpServletRequest;
import karypov.dolotbek.demo.config.LoginAttemptService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final LoginAttemptService attemptService;

    public LoginController(LoginAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model) {
        String ip = request.getRemoteAddr();
        model.addAttribute("blockedMinutes", attemptService.minutesLeft(ip));
        model.addAttribute("attemptsLeft", attemptService.attemptsLeft(ip));
        return "login";
    }
}