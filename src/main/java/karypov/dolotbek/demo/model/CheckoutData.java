package karypov.dolotbek.demo.model;

public record CheckoutData(String fullName, String phone, String email,
                           String cardNumber, String cardExpiry, String cardCvv) {
}