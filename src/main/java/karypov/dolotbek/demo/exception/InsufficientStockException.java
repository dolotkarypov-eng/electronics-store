package karypov.dolotbek.demo.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int available, int requested) {
        super("Недостаточно товара «" + productName + "»: на складе " + available
                + ", запрошено " + requested);
    }
}