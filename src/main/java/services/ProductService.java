package services;

import models.Product;

// TODO: adjust these imports to the real packages of the other modules (check src/main/java).
import structures.OrderQueue;
import structures.ProductBST;
import structures.ProductHashTable;
import structures.ProductIdGenerator;
import structures.ShoppingCart;

/**
 * Member 09 - Product & inventory management.
 *
 * Adds, removes and updates products through the BST and the hash table so that
 * both structures always reference the SAME Product object and stay synchronized.
 *
 * Every operation validates first and mutates second, so an invalid or rejected
 * operation leaves the store in its previous valid state.
 *
 * Assumed contracts from the other modules (agree them with the team leader):
 *   ProductBST        : void insert(Product p);  boolean delete(int price, int productId);  void display();
 *   ProductHashTable  : void insert(Product p);  Product lookup(int productId);
 *                       boolean delete(int productId);  int count();
 *   ProductIdGenerator: int nextId();            // starts at 1001, never reuses
 *   ShoppingCart      : boolean containsProduct(int productId);
 *   OrderQueue        : boolean containsProduct(int productId);
 */
public class ProductService {

    private final ProductBST bst;
    private final ProductHashTable hashTable;
    private final ProductIdGenerator idGenerator;
    private final ShoppingCart cart;
    private final OrderQueue orderQueue;

    public ProductService(ProductBST bst, ProductHashTable hashTable,
                          ProductIdGenerator idGenerator,
                          ShoppingCart cart, OrderQueue orderQueue) {
        this.bst = bst;
        this.hashTable = hashTable;
        this.idGenerator = idGenerator;
        this.cart = cart;
        this.orderQueue = orderQueue;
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

        Product product = new Product(idGenerator.nextId(), name.trim(), category.trim(), price, stock);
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

        if (cart.containsProduct(productId)) {
            throw new IllegalStateException(
                "Cannot remove product " + productId + ": it is in the shopping cart.");
        }
        if (orderQueue.containsProduct(productId)) {
            throw new IllegalStateException(
                "Cannot remove product " + productId + ": it is in a pending order.");
        }

        // BST is keyed by (price, id), so delete using the product's current price.
        bst.delete(product.getPrice(), product.getProductId());
        hashTable.delete(productId);
    }

    /**
     * Changes the price. The BST node is deleted using the OLD key and
     * re-inserted using the NEW key, so the tree order is preserved.
     */
    public void updatePrice(int productId, int newPrice) {
        Product product = requireProduct(productId);
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Price must be a positive whole number.");
        }
        if (newPrice == product.getPrice()) {
            return; // nothing to change
        }

        bst.delete(product.getPrice(), product.getProductId()); // old key
        product.updatePrice(newPrice);                          // shared object: hash table sees it too
        bst.insert(product);                                    // new key
    }

    /** Sets the stock to a new absolute value (zero is allowed, negative is not). */
    public void updateStock(int productId, int newStock) {
        Product product = requireProduct(productId);
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        product.updateStock(newStock); // no BST change needed: stock is not part of the key
    }

    /** Number of products in the catalog. */
    public int count() {
        return hashTable.count();
    }

    /** Displays the catalog (BST structure). */
    public void display() {
        bst.display();
    }

    // ---------------------------------------------------------------- helpers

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
