package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcSupplierRepository implements SupplierRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcSupplierRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // превращает одну строку из базы в объект Supplier
    private final RowMapper<Supplier> mapper = (rs, rowNum) -> new Supplier(
            rs.getLong("id"),
            rs.getString("company_name"),
            rs.getString("contact_email")
    );

    @Override
    public List<Supplier> findAll() {
        return jdbcTemplate.query("SELECT * FROM suppliers", mapper);
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        List<Supplier> result = jdbcTemplate.query(
                "SELECT * FROM suppliers WHERE id = ?", mapper, id);
        return result.stream().findFirst();
    }
}