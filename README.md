# Electronics Store (Spring Boot Web Application)

Веб-магазин электроники на Spring Boot, демонстрирующий принципы ООП, многослойную архитектуру (Controller → Service → Repository), работу с реляционной базой данных H2 через `JdbcTemplate` и веб-интерфейс на Thymeleaf.

## Основные возможности

- **Клиентская часть (Customer Flow):** просмотр каталога товаров, карточка товара с характеристиками, работа с корзиной и оформление заказа.
- **Админ-панель (Admin Panel):** вход в систему, дашборд со статистикой, добавление, редактирование и удаление товаров, управление заказами.
- **Безопасность:** Spring Security с защитой от перебора паролей (`LoginAttemptService`, `LoginBlockFilter`).
- **Бизнес-логика и исключения:** проверка остатков на складе и обработка ошибок через собственные исключения (`ProductNotFoundException`, `InsufficientStockException`, `PaymentFailedException`, `ProductInUseException`) и `GlobalExceptionHandler`.

## Архитектура проекта

- `model/` — сущности предметной области (`Product`, `Supplier`, `Customer`, `Order`, `OrderItem`, `OrderStatus`, `PaymentStatus`, `Cart`, `CartLine`, `CheckoutData`) и интерфейсы `Taxable`, `Discountable`.
- `repository/` — интерфейсы репозиториев (`ProductRepository`, `SupplierRepository`, `CustomerRepository`, `OrderRepository`) и их JDBC-реализации.
- `service/` — бизнес-логика (`ProductService`, `OrderService`, `SupplierService`, `PaymentService`, `StatsService`).
- `controller/` — веб-контроллеры и REST API (`ShopController`, `AdminController`, `ProductController`, `OrderController`, `LoginController`).
- `config/` — конфигурация безопасности, перехватчики и инициализация базы данных.
- `exception/` — пользовательские исключения.

## Требования

- Java 17
- Maven (или встроенный Maven Wrapper `mvnw`)

## Запуск проекта

1. Перейдите в папку с `pom.xml`:
   ```bash
   cd demo