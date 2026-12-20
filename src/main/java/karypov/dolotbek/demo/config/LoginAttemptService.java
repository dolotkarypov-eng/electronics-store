package karypov.dolotbek.demo.config;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 3;                 // сколько ошибок разрешено
    private static final long LOCK_MILLIS = 5 * 60 * 1000;    // на сколько блокируем (5 минут)

    private static class Attempt {
        int failures;
        long lockedUntil;   // 0 = не заблокирован
    }

    private final Map<String, Attempt> attempts = new HashMap<>();

    public synchronized void loginFailed(String ip) {
        Attempt a = current(ip);
        if (a == null) {
            a = new Attempt();
            attempts.put(ip, a);
        }
        a.failures++;
        if (a.failures >= MAX_ATTEMPTS) {
            a.lockedUntil = System.currentTimeMillis() + LOCK_MILLIS;
        }
    }

    public synchronized void loginSucceeded(String ip) {
        attempts.remove(ip);
    }

    public synchronized boolean isBlocked(String ip) {
        return minutesLeft(ip) > 0;
    }

    // сколько минут осталось до конца блокировки (0 = нет блокировки)
    public synchronized long minutesLeft(String ip) {
        Attempt a = current(ip);
        if (a == null || a.lockedUntil == 0) {
            return 0;
        }
        long left = a.lockedUntil - System.currentTimeMillis();
        return (left + 59_999) / 60_000;   // округляем вверх
    }

    public synchronized int attemptsLeft(String ip) {
        Attempt a = current(ip);
        return a == null ? MAX_ATTEMPTS : Math.max(0, MAX_ATTEMPTS - a.failures);
    }

    // возвращает запись, а если блокировка уже закончилась, стирает её
    private Attempt current(String ip) {
        Attempt a = attempts.get(ip);
        if (a != null && a.lockedUntil != 0 && a.lockedUntil <= System.currentTimeMillis()) {
            attempts.remove(ip);
            return null;
        }
        return a;
    }
}