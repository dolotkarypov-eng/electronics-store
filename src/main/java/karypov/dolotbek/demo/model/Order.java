package karypov.dolotbek.demo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private Long id;
    private Customer customer;                          // связь 1:N: у заказа один клиент
    private LocalDateTime createdAt;
    private OrderStatus status = OrderStatus.NEW;
    private List<OrderItem> items = new ArrayList<>();  // в заказе много позиций
    private PaymentStatus paymentStatus;
    private String cardLast4;

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public Order() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public List<OrderItem> getItems() { return items; }

    public void addItem(OrderItem item) { items.add(item); }

    public double getTotal() {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getTotal();
        }
        return sum;
    }
}