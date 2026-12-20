package karypov.dolotbek.demo.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Product implements Taxable, Discountable, Comparable<Product> {
    private Long id;
    private String name;
    private String brand;
    private double price;
    private int quantity;
    private int warrantyMonths;
    private Supplier supplier;
    private String category;
    private String description;
    private String specs;       // "Название: значение|Название: значение|..."
    private String imageUrl;

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSpecs() { return specs; }
    public void setSpecs(String specs) { this.specs = specs; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    // для страницы товара: превращает строку в список пар
    public List<Spec> getSpecList() {
        List<Spec> result = new ArrayList<>();
        if (specs == null || specs.isBlank()) return result;
        for (String line : specs.split("\\|")) {
            int i = line.indexOf(':');
            if (i > 0) {
                result.add(new Spec(line.substring(0, i).trim(), line.substring(i + 1).trim()));
            }
        }
        return result;
    }

    // для формы админа: по одной характеристике в строке
    public String getSpecsText() {
        return specs == null ? "" : specs.replace("|", "\n");
    }

    public static class Spec {
        private final String name;
        private final String value;

        public Spec(String name, String value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public String getValue() { return value; }
    }

    public Product() {}

    public Product(Long id, String name, String brand, double price,
                   int quantity, int warrantyMonths, Supplier supplier) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        setPrice(price);
        setQuantity(quantity);
        this.warrantyMonths = warrantyMonths;
        this.supplier = supplier;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной");
        this.price = price;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Остаток не может быть отрицательным");
        this.quantity = quantity;
    }

    public boolean isInStock() { return quantity > 0; }

    @Override
    public double calculateTax() { return price * 0.12; }

    public double getFinalPrice() { return price + calculateTax(); }

    @Override
    public double getDiscountedPrice() { return getFinalPrice() * 0.90; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((Product) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public int compareTo(Product other) { return this.name.compareToIgnoreCase(other.name); }

    @Override
    public String toString() { return brand + " " + name; }
}