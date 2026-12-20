package karypov.dolotbek.demo.controller;
import org.springframework.web.bind.annotation.ResponseBody;
import karypov.dolotbek.demo.exception.InsufficientStockException;
import karypov.dolotbek.demo.exception.PaymentFailedException;
import karypov.dolotbek.demo.exception.ProductNotFoundException;
import karypov.dolotbek.demo.model.*;
import karypov.dolotbek.demo.service.OrderService;
import karypov.dolotbek.demo.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class ShopController {

    private final ProductService productService;
    private final OrderService orderService;
    private final Cart cart;

    public ShopController(ProductService productService, OrderService orderService, Cart cart) {
        this.productService = productService;
        this.orderService = orderService;
        this.cart = cart;
    }

    @GetMapping("/")
    public String catalog(Model model) {
        List<Product> products = productService.getAll();
        model.addAttribute("products", products);
        model.addAttribute("categories", products.stream()
                .map(Product::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .toList());
        model.addAttribute("cartCount", cart.count());
        return "catalog";
    }

    @GetMapping("/product/{id}")
    public String productPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getById(id));
        model.addAttribute("cartCount", cart.count());
        return "product";
    }

    @PostMapping("/cart/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestParam Long productId,
                                         @RequestParam(defaultValue = "1") int quantity) {
        try {
            Product product = productService.getById(productId);
            if (quantity < 1) {
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }
            int alreadyInCart = cart.getItems().getOrDefault(productId, 0);
            if (alreadyInCart + quantity > product.getQuantity()) {
                throw new InsufficientStockException(
                        product.getName(), product.getQuantity(), alreadyInCart + quantity);
            }
            cart.add(productId, quantity);
            return Map.of("ok", true, "count", cart.count(),
                    "message", product.getName() + " добавлен в корзину");
        } catch (ProductNotFoundException | IllegalArgumentException | InsufficientStockException e) {
            return Map.of("ok", false, "count", cart.count(), "message", e.getMessage());
        }
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String viewCart(Model model) {
        fillCart(model);
        return "cart";
    }

    // страница оплаты
    @GetMapping("/checkout")
    public String checkoutPage(Model model) {
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        fillCart(model);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String fullName,
                           @RequestParam String phone,
                           @RequestParam(defaultValue = "") String email,
                           @RequestParam String cardNumber,
                           @RequestParam String cardExpiry,
                           @RequestParam String cardCvv,
                           Model model,
                           RedirectAttributes redirect) {
        try {
            CheckoutData data = new CheckoutData(fullName, phone, email, cardNumber, cardExpiry, cardCvv);
            Order order = orderService.placeOrder(data, cart.getItems());
            cart.clear();
            model.addAttribute("order", order);
            model.addAttribute("cartCount", 0);
            return "success";
        } catch (InsufficientStockException | ProductNotFoundException
                 | IllegalArgumentException | PaymentFailedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            // возвращаем введённые данные (кроме карты, её не храним)
            redirect.addFlashAttribute("fullName", fullName);
            redirect.addFlashAttribute("phone", phone);
            redirect.addFlashAttribute("email", email);
            return "redirect:/checkout";
        }
    }

    private void fillCart(Model model) {
        List<CartLine> lines = new ArrayList<>();
        double total = 0;
        for (Map.Entry<Long, Integer> e : cart.getItems().entrySet()) {
            CartLine line = new CartLine(productService.getById(e.getKey()), e.getValue());
            lines.add(line);
            total += line.getTotal();
        }
        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        model.addAttribute("cartCount", cart.count());
    }
}