package karypov.dolotbek.demo.model;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@SessionScope
public class Cart {
    private final Map<Long, Integer> items = new LinkedHashMap<>();   // id товара -> штук

    public void add(Long productId, int quantity) {
        if (quantity > 0) {
            items.merge(productId, quantity, Integer::sum);
        }
    }

    public void remove(Long productId) { items.remove(productId); }
    public void clear() { items.clear(); }
    public Map<Long, Integer> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }

    public int count() {
        int sum = 0;
        for (int q : items.values()) sum += q;
        return sum;
    }
}