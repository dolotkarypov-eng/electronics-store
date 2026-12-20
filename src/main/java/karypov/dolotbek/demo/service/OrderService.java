package karypov.dolotbek.demo.service;

import karypov.dolotbek.demo.model.*;
import karypov.dolotbek.demo.repository.CustomerRepository;
import karypov.dolotbek.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductService productService,
                        PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productService = productService;
        this.paymentService = paymentService;
    }

    // cart: id товара -> сколько штук
    @Transactional
    public Order placeOrder(CheckoutData data, Map<Long, Integer> cart) {
        if (data.fullName() == null || data.fullName().isBlank()) {
            throw new IllegalArgumentException("Укажите имя");
        }
        String phone = data.phone() == null ? "" : data.phone().replaceAll("\\D", "");
        if (phone.length() < 9 || phone.length() > 15) {
            throw new IllegalArgumentException("Укажите корректный номер телефона");
        }
        String email = data.email() == null ? "" : data.email().trim();
        if (!email.isEmpty() && !email.contains("@")) {
            throw new IllegalArgumentException("Неверный формат email");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Корзина пуста");
        }

        Customer customer = customerRepository.findByPhone(phone)
                .orElseGet(() -> customerRepository.save(
                        new Customer(null, data.fullName().trim(), phone, email.isEmpty() ? null : email)));

        Order order = new Order();
        order.setCustomer(customer);

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productService.reserve(entry.getKey(), entry.getValue());
            double price = Math.round(product.getFinalPrice() * 100) / 100.0;
            order.addItem(new OrderItem(null, product, entry.getValue(), price));
        }

        // если банк откажет, будет исключение, и @Transactional откатит списание товара
        String last4 = paymentService.charge(order.getTotal(), data.cardNumber(),
                data.cardExpiry(), data.cardCvv(), data.fullName());
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setCardLast4(last4);

        return orderRepository.save(order);
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    @Transactional
    public void changeStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Заказ уже отменён, статус менять нельзя");
        }
        // отмена: возвращаем товар на склад и деньги клиенту
        if (status == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                productService.restock(item.getProduct().getId(), item.getQuantity());
            }
            orderRepository.updatePaymentStatus(orderId, PaymentStatus.REFUNDED);
        }
        orderRepository.updateStatus(orderId, status);
    }
}