package karypov.dolotbek.demo.model;

public record CartLine(Product product, int quantity) {
    public double getTotal() {
        return product.getFinalPrice() * quantity;
    }
}