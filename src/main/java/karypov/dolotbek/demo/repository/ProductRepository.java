package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(Long id);
    Product save(Product product);
    void update(Product product);
    void deleteById(Long id);
}