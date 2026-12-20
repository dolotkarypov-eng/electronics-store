package karypov.dolotbek.demo.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super("Товар с id " + id + " не найден");
    }
}