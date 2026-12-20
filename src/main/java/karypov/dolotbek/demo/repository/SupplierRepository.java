package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository {
    List<Supplier> findAll();
    Optional<Supplier> findById(Long id);
}