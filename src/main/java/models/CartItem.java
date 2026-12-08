package models;

public class CartItem {
    private final int productId;
    private int quantity;

    public CartItem(int productId, int quantity) {
        if (productId <= 0) {
            throw new IllegalArgumentException("invalid product id");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void updateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Product ID: " + productId +
                "\nQuantity: " + quantity;
    }
}
