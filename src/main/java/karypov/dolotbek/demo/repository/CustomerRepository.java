package karypov.dolotbek.demo.repository;

import karypov.dolotbek.demo.model.Customer;
import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findByPhone(String phone);
    Customer save(Customer customer);
}