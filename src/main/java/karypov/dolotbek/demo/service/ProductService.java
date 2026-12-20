package karypov.dolotbek.demo.service;
import karypov.dolotbek.demo.exception.InsufficientStockException;
import karypov.dolotbek.demo.exception.ProductNotFoundException;
import karypov.dolotbek.demo.model.Product;
import karypov.dolotbek.demo.exception.ProductInUseException;
import org.springframework.dao.DataIntegrityViolationException;
import karypov.dolotbek.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
    public Product create(Product product) {
        validate(product);
        return productRepository.save(product);
    }

    public void update(Product product) {
        getById(product.getId());          // если нет такого товара, будет исключение
        validate(product);
        productRepository.update(product);
    }

    public void delete(Long id) {
        Product product = getById(id);
        try {
            productRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // база не даёт удалить товар, на который ссылаются order_items
            throw new ProductInUseException(product.getName());
        }
    }

    // бизнес-правило: списать товар со склада
    public Product reserve(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
        Product product = getById(id);
        if (product.getQuantity() < quantity) {
            throw new InsufficientStockException(
                    product.getName(), product.getQuantity(), quantity);
        }
        product.setQuantity(product.getQuantity() - quantity);
        productRepository.update(product);
        return product;
    }
    // вернуть товар на склад
    public void restock(Long id, int quantity) {
        Product product = getById(id);
        product.setQuantity(product.getQuantity() + quantity);
        productRepository.update(product);
    }

    private void validate(Product p) {
        if (p.getName() == null || p.getName().isBlank()) {
            throw new IllegalArgumentException("Название товара обязательно");
        }
        if (p.getBrand() == null || p.getBrand().isBlank()) {
            throw new IllegalArgumentException("Бренд обязателен");
        }
        if (p.getPrice() <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше нуля");
        }
        if (p.getSupplier() == null || p.getSupplier().getId() == null) {
            throw new IllegalArgumentException("Нужно выбрать поставщика");
        }
    }
}