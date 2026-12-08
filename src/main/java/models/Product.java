package models;

public class Product {
    private final int productId;
    private final String name;
    private final String category;
    private int price;
    private int stock;

    public Product(int productId, String name, String category, int price, int stock) {
        if (productId <= 0) {
            throw new IllegalArgumentException("invalid product id");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("product name must be a non-empty string");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("product category must be a non-empty string");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("price must be a positive number");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("stock must be a positive number");
        }
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void updatePrice(int newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("price must be a positive number");
        }
        price = newPrice;
    }

    public void updateStock(int newStockCount) {
        if (newStockCount < 0)
            throw new IllegalArgumentException("stock must be a positive number");
        stock = newStockCount;
    }

    @Override
    public String toString() {
        return "Product ID: " + productId +
                "\nName: " + name +
                "\nCategory: " + category +
                "\nPrice: " + price +
                "\nStock: " + stock;
    }
}
