package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Customer> mapper = (rs, rowNum) -> new Customer(
            rs.getLong("id"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("email"));

    @Override
    public Optional<Customer> findByPhone(String phone) {
        List<Customer> result = jdbcTemplate.query(
                "SELECT * FROM customers WHERE phone = ?", mapper, phone);
        return result.stream().findFirst();
    }

    @Override
    public Customer save(Customer customer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO customers (full_name, phone, email) VALUES (?, ?, ?)",
                    new String[]{"id"});
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            return ps;
        }, keyHolder);
        customer.setId(keyHolder.getKey().longValue());
        return customer;
    }
}