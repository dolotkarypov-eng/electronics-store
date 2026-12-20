package karypov.dolotbek.demo.config;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
public class LoginAttemptListener {

    private final LoginAttemptService attemptService;

    public LoginAttemptListener(LoginAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        attemptService.loginFailed(ipOf(event.getAuthentication()));
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        attemptService.loginSucceeded(ipOf(event.getAuthentication()));
    }

    private String ipOf(Authentication authentication) {
        Object details = authentication.getDetails();
        if (details instanceof WebAuthenticationDetails web) {
            return web.getRemoteAddress();
        }
        return "unknown";
    }
}