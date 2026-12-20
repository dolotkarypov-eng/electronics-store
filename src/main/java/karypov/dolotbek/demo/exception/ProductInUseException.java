package karypov.dolotbek.demo.exception;

public class ProductInUseException extends RuntimeException {
    public ProductInUseException(String productName) {
        super("Нельзя удалить «" + productName + "»: товар уже есть в заказах");
    }
}