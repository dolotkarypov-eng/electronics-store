package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ProductRepository productRepository;

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate, ProductRepository productRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.productRepository = productRepository;
    }

    private static final String SELECT_SQL =
            "SELECT o.id, o.created_at, o.status, o.payment_status, o.card_last4, " +
                    "       c.id AS customer_id, c.full_name, c.phone, c.email " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.id ";

    private final RowMapper<Order> mapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        order.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
        order.setCardLast4(rs.getString("card_last4"));
        order.setCustomer(new Customer(
                rs.getLong("customer_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email")));
        return order;
    };

    private Order loadItems(Order order) {
        List<OrderItem> items = jdbcTemplate.query(
                "SELECT * FROM order_items WHERE order_id = ?",
                (rs, rowNum) -> {
                    Product product = productRepository.findById(rs.getLong("product_id")).orElseThrow();
                    return new OrderItem(rs.getLong("id"), product,
                            rs.getInt("quantity"), rs.getDouble("unit_price"));
                }, order.getId());
        items.forEach(order::addItem);
        return order;
    }

    @Override
    public Order save(Order order) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, status, payment_status, card_last4) VALUES (?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setLong(1, order.getCustomer().getId());
            ps.setString(2, order.getStatus().name());
            ps.setString(3, order.getPaymentStatus().name());
            ps.setString(4, order.getCardLast4());
            return ps;
        }, keyHolder);
        order.setId(keyHolder.getKey().longValue());
        order.setCreatedAt(LocalDateTime.now());

        for (OrderItem item : order.getItems()) {
            jdbcTemplate.update(
                    "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                    order.getId(), item.getProduct().getId(), item.getQuantity(), item.getUnitPrice());
        }
        return order;
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = jdbcTemplate.query(SELECT_SQL + "ORDER BY o.id DESC", mapper);
        orders.forEach(this::loadItems);
        return orders;
    }

    @Override
    public Optional<Order> findById(Long id) {
        List<Order> result = jdbcTemplate.query(SELECT_SQL + "WHERE o.id = ?", mapper, id);
        return result.stream().findFirst().map(this::loadItems);
    }

    @Override
    public void updateStatus(Long id, OrderStatus status) {
        jdbcTemplate.update("UPDATE orders SET status = ? WHERE id = ?", status.name(), id);
    }

    @Override
    public void updatePaymentStatus(Long id, PaymentStatus status) {
        jdbcTemplate.update("UPDATE orders SET payment_status = ? WHERE id = ?", status.name(), id);
    }
}