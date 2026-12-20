package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Product;
import karypov.dolotbek.demo.model.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProductRepository implements ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_SQL =
            "SELECT p.id, p.name, p.brand, p.price, p.quantity, p.warranty_months, " +
                    "       p.category, p.description, p.specs, p.image_url, " +
                    "       s.id AS supplier_id, s.company_name, s.contact_email " +
                    "FROM products p JOIN suppliers s ON p.supplier_id = s.id ";

    private final RowMapper<Product> mapper = (rs, rowNum) -> {
        Supplier supplier = new Supplier(
                rs.getLong("supplier_id"),
                rs.getString("company_name"),
                rs.getString("contact_email"));
        Product product = new Product(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("brand"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getInt("warranty_months"),
                supplier);
        product.setCategory(rs.getString("category"));
        product.setDescription(rs.getString("description"));
        product.setSpecs(rs.getString("specs"));
        product.setImageUrl(rs.getString("image_url"));
        return product;
    };

    @Override
    public List<Product> findAll() {
        return jdbcTemplate.query(SELECT_SQL + "ORDER BY p.id", mapper);
    }

    @Override
    public Optional<Product> findById(Long id) {
        List<Product> result = jdbcTemplate.query(SELECT_SQL + "WHERE p.id = ?", mapper, id);
        return result.stream().findFirst();
    }

    @Override
    public Product save(Product product) {
        String sql = "INSERT INTO products (name, brand, price, quantity, warranty_months, " +
                "category, description, specs, image_url, supplier_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            var ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, product.getName());
            ps.setString(2, product.getBrand());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getQuantity());
            ps.setInt(5, product.getWarrantyMonths());
            ps.setString(6, product.getCategory());
            ps.setString(7, product.getDescription());
            ps.setString(8, product.getSpecs());
            ps.setString(9, product.getImageUrl());
            ps.setLong(10, product.getSupplier().getId());
            return ps;
        }, keyHolder);
        product.setId(keyHolder.getKey().longValue());
        return product;
    }

    @Override
    public void update(Product product) {
        jdbcTemplate.update(
                "UPDATE products SET name = ?, brand = ?, price = ?, quantity = ?, warranty_months = ?, " +
                        "category = ?, description = ?, specs = ?, image_url = ?, supplier_id = ? WHERE id = ?",
                product.getName(), product.getBrand(), product.getPrice(),
                product.getQuantity(), product.getWarrantyMonths(),
                product.getCategory(), product.getDescription(),
                product.getSpecs(), product.getImageUrl(),
                product.getSupplier().getId(), product.getId());
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM products WHERE id = ?", id);
    }
}