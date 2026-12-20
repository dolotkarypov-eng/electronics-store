package karypov.dolotbek.demo.service;

import karypov.dolotbek.demo.model.Order;
import karypov.dolotbek.demo.model.OrderStatus;
import karypov.dolotbek.demo.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {

    private static final int LOW_STOCK_LIMIT = 5;   // «мало на складе»: 5 штук и меньше

    public record DashboardStats(double revenue, int ordersTotal, int ordersNew,
                                 int productsTotal, List<Product> lowStock,
                                 List<Order> recentOrders) {}

    private final OrderService orderService;
    private final ProductService productService;

    public StatsService(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    public DashboardStats getDashboardStats() {
        List<Order> orders = orderService.getAll();
        List<Product> products = productService.getAll();

        double revenue = 0;
        int newOrders = 0;
        for (Order order : orders) {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                revenue += order.getTotal();      // отменённые заказы в выручку не входят
            }
            if (order.getStatus() == OrderStatus.NEW) {
                newOrders++;
            }
        }
        List<Product> lowStock = products.stream()
                .filter(p -> p.getQuantity() <= LOW_STOCK_LIMIT)
                .toList();
        List<Order> recent = orders.stream().limit(5).toList();

        return new DashboardStats(revenue, orders.size(), newOrders,
                products.size(), lowStock, recent);
    }
}