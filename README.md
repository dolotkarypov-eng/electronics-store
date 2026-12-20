# Electronics Store (Spring Boot Web Application)

A Spring Boot web application for an electronics store demonstrating Object-Oriented Programming (OOP) principles, multi-layered architecture (Controller → Service → Repository), relational database integration (H2 via `JdbcTemplate`), and a Thymeleaf-based web interface.

**GitHub Repository:** https://github.com/dolotkarypov-eng/electronics-store

## Key Features

- **Customer Flow:** Browse the product catalog, view product details and specifications, manage the shopping cart, and complete checkout.
- **Admin Panel:** Secure login, analytics dashboard, full CRUD management for products, and order status management.
- **Security:** Spring Security authentication with brute-force login protection (`LoginAttemptService`, `LoginBlockFilter`).
- **Business Logic & Exception Handling:** Stock validation and custom exceptions (`ProductNotFoundException`, `InsufficientStockException`, `PaymentFailedException`, `ProductInUseException`) handled via `GlobalExceptionHandler`.

## Project Architecture

- `model/` — Domain entities (`Product`, `Supplier`, `Customer`, `Order`, `OrderItem`, `OrderStatus`, `PaymentStatus`, `Cart`, `CartLine`, `CheckoutData`) and interfaces (`Taxable`, `Discountable`).
- `repository/` — Repository interfaces (`ProductRepository`, `SupplierRepository`, `CustomerRepository`, `OrderRepository`) and their `JdbcTemplate` implementations.
- `service/` — Business logic layer (`ProductService`, `OrderService`, `SupplierService`, `PaymentService`, `StatsService`).
- `controller/` — Web controllers and REST API (`ShopController`, `AdminController`, `ProductController`, `OrderController`, `LoginController`).
- `config/` — Security configuration, interceptors, and database initializer.
- `exception/` — Custom application exceptions.

## Prerequisites

- Java 17
- Maven (or the included Maven Wrapper `mvnw` / `mvnw.cmd`)

## How to Run

1. Clone the repository:
   ```bash
   git clone [https://github.com/dolotkarypov-eng/electronics-store.git](https://github.com/dolotkarypov-eng/electronics-store.git)