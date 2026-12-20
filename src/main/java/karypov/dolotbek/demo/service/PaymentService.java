package karypov.dolotbek.demo.service;

import karypov.dolotbek.demo.exception.PaymentFailedException;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@Service
public class PaymentService {

    // Учебная имитация оплаты. Возвращает последние 4 цифры карты.
    public String charge(double amount, String cardNumber, String expiry, String cvv, String holder) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("\\D", "");

        if (digits.length() < 13 || digits.length() > 19 || !passesLuhn(digits)) {
            throw new PaymentFailedException("Неверный номер карты");
        }
        checkExpiry(expiry);
        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            throw new PaymentFailedException("Неверный CVV-код");
        }
        if (holder == null || holder.isBlank()) {
            throw new PaymentFailedException("Укажите имя владельца карты");
        }
        if (digits.endsWith("0002")) {
            throw new PaymentFailedException("Банк отклонил платёж: недостаточно средств");
        }
        return digits.substring(digits.length() - 4);
    }

    // алгоритм Луна: так проверяют, что номер карты «настоящий»
    private boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (doubleIt) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    private void checkExpiry(String expiry) {
        if (expiry == null || !expiry.trim().matches("\\d{2}/\\d{2}")) {
            throw new PaymentFailedException("Срок действия укажите в формате ММ/ГГ");
        }
        String[] parts = expiry.trim().split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        if (month < 1 || month > 12) {
            throw new PaymentFailedException("Неверный месяц в сроке действия");
        }
        if (YearMonth.of(year, month).isBefore(YearMonth.now())) {
            throw new PaymentFailedException("Срок действия карты истёк");
        }
    }
}