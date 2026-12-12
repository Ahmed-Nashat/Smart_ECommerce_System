package services;

import models.Product;
import models.structures.bst.BSTNode;
import models.structures.bst.ProductBST;
import structures.hashtable.ProductHashTable;
import structures.hashtable.ProductIdGenerator;

/**
 * Member 09 - Product & inventory management.
 *
 * Adds, removes and updates products through the BST and the hash table so that
 * both structures always reference the SAME Product object and stay synchronized.
 *
 * Every operation validates first and mutates second, so an invalid or rejected
 * operation leaves the store in its previous valid state.
 */
public class ProductService {

    /** Hook for checking whether a product ID is referenced by another module (e.g. cart or order queue). */
    public interface ProductUsageCheck {
        boolean containsProduct(int productId);
    }

    private final ProductBST bst;
    private final ProductHashTable hashTable;
    private final ProductUsageCheck cartCheck;
    private final ProductUsageCheck orderCheck;

    public ProductService(ProductBST bst, ProductHashTable hashTable) {
        this(bst, hashTable, null, null);
    }

    public ProductService(ProductBST bst, ProductHashTable hashTable,
                          ProductUsageCheck cartCheck, ProductUsageCheck orderCheck) {
        if (bst == null || hashTable == null) {
            throw new IllegalArgumentException("BST and hash table must not be null.");
        }
        this.bst = bst;
        this.hashTable = hashTable;
        this.cartCheck = cartCheck != null ? cartCheck : id -> false;
        this.orderCheck = orderCheck != null ? orderCheck : id -> false;
    }

    /** Adds a product. The ID is generated only after all inputs are valid. */
    public Product addProduct(String name, String category, int price, int stock) {
        if (isBlank(name)) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (isBlank(category)) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be a positive whole number.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }

        Product product = new Product(ProductIdGenerator.generateId(), name.trim(), category.trim(), price, stock);
        bst.insert(product);
        hashTable.insert(product);
        return product;
    }

    /**
     * Removes a product from both structures.
     * Rejected if the product is in the cart or in a pending order.
     */
    public void removeProduct(int productId) {
        Product product = requireProduct(productId);

        if (cartCheck.containsProduct(productId)) {
            throw new IllegalStateException(
                "Cannot remove product " + productId + ": it is in the shopping cart.");
        }
        if (orderCheck.containsProduct(productId)) {
            throw new IllegalStateException(
                "Cannot remove product " + productId + ": it is in a pending order.");
        }

        bst.delete(product);
        hashTable.delete(productId);
    }

    /**
     * Changes the price. Since Product.price is immutable, a new Product instance is created
     * and both the BST and hash table are updated to reference that same instance.
     */
    public void updatePrice(int productId, int newPrice) {
        Product product = requireProduct(productId);
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Price must be a positive whole number.");
        }
        if (newPrice == product.getPrice()) {
            return;
        }

        Product updated = new Product(
                product.getProductId(),
                product.getName(),
                product.getCategory(),
                newPrice,
                product.getStock()
        );
        bst.delete(product);
        bst.insert(updated);
        hashTable.insert(updated);
    }

    /** Sets the stock to a new absolute value (zero is allowed, negative is not). */
    public void updateStock(int productId, int newStock) {
        Product product = requireProduct(productId);
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        product.updateStock(newStock);
    }

    /** Number of products in the catalog. */
    public int count() {
        return hashTable.count();
    }

    /** Displays the catalog in ascending price order. */
    public void display() {
        if (bst.isEmpty()) {
            System.out.println("Catalog is empty.");
            return;
        }
        displayInOrder(bst.getRoot());
    }

    // ---------------------------------------------------------------- helpers

    private void displayInOrder(BSTNode node) {
        if (node == null) {
            return;
        }
        displayInOrder(node.getLeft());
        System.out.println(node.getProduct());
        System.out.println("---");
        displayInOrder(node.getRight());
    }

    private Product requireProduct(int productId) {
        Product product = hashTable.lookup(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product " + productId + " not found.");
        }
        return product;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
