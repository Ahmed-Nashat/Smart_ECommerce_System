package services;

import models.Product;
import models.structures.bst.BSTNode;
import models.structures.bst.ProductBST;
import structures.hashtable.ProductHashTable;
import structures.hashtable.ProductIdGenerator;

public class ProductService {

    public interface ProductUsageCheck {
        boolean containsProduct(int productId);
    }

    private final ProductBST bst;
    private final ProductHashTable hashTable;
    private final ProductIdGenerator idGenerator;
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
        this.idGenerator = new ProductIdGenerator();
        this.cartCheck = cartCheck != null ? cartCheck : id -> false;
        this.orderCheck = orderCheck != null ? orderCheck : id -> false;
    }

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

    public void updateStock(int productId, int newStock) {
        Product product = requireProduct(productId);
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        product.updateStock(newStock);
    }

    public int count() {
        return hashTable.count();
    }

    public void display() {
        if (bst.isEmpty()) {
            System.out.println("Catalog is empty.");
            return;
        }
        displayInOrder(bst.getRoot());
    }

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
