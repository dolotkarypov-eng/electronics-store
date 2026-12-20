package karypov.dolotbek.demo.controller;

import karypov.dolotbek.demo.exception.ProductInUseException;
import karypov.dolotbek.demo.exception.ProductNotFoundException;
import karypov.dolotbek.demo.model.OrderStatus;
import karypov.dolotbek.demo.model.Product;
import karypov.dolotbek.demo.service.OrderService;
import karypov.dolotbek.demo.service.ProductService;
import karypov.dolotbek.demo.service.StatsService;
import karypov.dolotbek.demo.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final SupplierService supplierService;
    private final OrderService orderService;
    private final StatsService statsService;

    public AdminController(ProductService productService,
                           SupplierService supplierService,
                           OrderService orderService,
                           StatsService statsService) {
        this.productService = productService;
        this.supplierService = supplierService;
        this.orderService = orderService;
        this.statsService = statsService;
    }

    // страница «Обзор»
    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("stats", statsService.getDashboardStats());
        return "admin-dashboard";
    }

    // список товаров
    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.getAll());
        return "admin-products";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("suppliers", supplierService.getAll());
        model.addAttribute("formTitle", "Новый товар");
        return "product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getById(id));
        model.addAttribute("suppliers", supplierService.getAll());
        model.addAttribute("formTitle", "Редактирование товара");
        return "product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                              @RequestParam String name,
                              @RequestParam String brand,
                              @RequestParam double price,
                              @RequestParam int quantity,
                              @RequestParam int warrantyMonths,
                              @RequestParam Long supplierId,
                              @RequestParam(defaultValue = "") String category,
                              @RequestParam(defaultValue = "") String imageUrl,
                              @RequestParam(defaultValue = "") String description,
                              @RequestParam(defaultValue = "") String specsText,
                              RedirectAttributes redirect) {
        try {
            Product product = new Product(id, name, brand, price, quantity, warrantyMonths,
                    supplierService.getById(supplierId));
            product.setCategory(category);
            product.setImageUrl(imageUrl);
            product.setDescription(description);
            // строки из текстового поля склеиваем в одну через "|"
            product.setSpecs(Arrays.stream(specsText.split("\\R"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.joining("|")));
            if (id == null) {
                productService.create(product);
                redirect.addFlashAttribute("message", "Товар добавлен");
            } else {
                productService.update(product);
                redirect.addFlashAttribute("message", "Товар обновлён");
            }
        } catch (IllegalArgumentException | ProductNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            productService.delete(id);
            redirect.addFlashAttribute("message", "Товар удалён");
        } catch (ProductInUseException | ProductNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAll());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin-orders";
    }

    @PostMapping("/orders/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes redirect) {
        try {
            orderService.changeStatus(id, status);
            redirect.addFlashAttribute("message", "Статус заказа №" + id + " изменён");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}