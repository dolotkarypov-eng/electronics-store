package karypov.dolotbek.demo.controller;

import karypov.dolotbek.demo.model.CheckoutData;
import karypov.dolotbek.demo.model.Order;
import karypov.dolotbek.demo.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    public record OrderRequest(String fullName, String phone, String email,
                               String cardNumber, String cardExpiry, String cardCvv,
                               Map<Long, Integer> items) {}

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> getAll() {
        return orderService.getAll();
    }

    @PostMapping
    public Order place(@RequestBody OrderRequest r) {
        CheckoutData data = new CheckoutData(r.fullName(), r.phone(), r.email(),
                r.cardNumber(), r.cardExpiry(), r.cardCvv());
        return orderService.placeOrder(data, r.items());
    }
}