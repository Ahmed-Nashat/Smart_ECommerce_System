package services;

import models.Product;
import structures.bst.BSTSearch;
import structures.hashtable.ProductHashTable;
import structures.stack.RecentStack;

public class CustomerCatalogService {

    public interface CatalogTraversal {
        Product[] inorder();
        Product[] reverseInorder();
    }

    private final ProductHashTable hashTable;
    private final CatalogTraversal traversal;
    private final BSTSearch search;
    private final RecentStack recent;

    public CustomerCatalogService(ProductHashTable hashTable, CatalogTraversal traversal,
                                  BSTSearch search, RecentStack recent) {
        this.hashTable = hashTable;
        this.traversal = traversal;
        this.search = search;
        this.recent = recent;
    }

    public void browseAscending() {
        System.out.println("=== Products by price (low to high) ===");
        printProducts(traversal.inorder());
    }

    public void browseDescending() {
        System.out.println("=== Products by price (high to low) ===");
        printProducts(traversal.reverseInorder());
    }

    public Product viewProductById(int productId) {
        Product p = hashTable.lookup(productId);
        if (p == null) {
            System.out.println("Product " + productId + " not found.");
            return null;
        }
        recent.push(productId);
        System.out.println(format(p));
        return p;
    }

    public void searchByPrice(int price) {
        System.out.println("=== Products priced exactly " + price + " ===");
        printProducts(search.searchPrice(price));
    }

    public void searchByRange(int min, int max) {
        if (min > max) {
            System.out.println("Invalid range: min is greater than max.");
            return;
        }
        System.out.println("=== Products priced " + min + " to " + max + " (inclusive) ===");
        printProducts(search.searchRange(min, max));
    }

    public void recommendClosest(int budget) {
        if (budget <= 0) {
            System.out.println("Budget must be a positive whole number.");
            return;
        }
        Product p = search.findClosest(budget);
        System.out.println("=== Closest to budget " + budget + " ===");
        if (p == null) System.out.println("Catalog is empty.");
        else System.out.println(format(p));
    }

    public void recommendCheapest(int k) {
        if (k <= 0) {
            System.out.println("K must be positive.");
            return;
        }
        System.out.println("=== " + k + " cheapest products ===");
        printProducts(search.topKCheapest(k));
    }

    public void recommendMostExpensive(int k) {
        if (k <= 0) {
            System.out.println("K must be positive.");
            return;
        }
        System.out.println("=== " + k + " most expensive products ===");
        printProducts(search.topKExpensive(k));
    }

    public void showRecentHistory() {
        System.out.println("=== Recently viewed (newest first) ===");
        int shown = 0;
        for (int i = 0; i < recent.count(); i++) {
            Product p = hashTable.lookup(recent.getAt(i));
            if (p == null) continue;
            System.out.println("  " + (++shown) + ". " + format(p));
        }
        if (shown == 0) System.out.println("  (nothing to show)");
    }

    public int count() { return recent.count(); }

    public void display() { showRecentHistory(); }

    private void printProducts(Product[] products) {
        if (products == null || products.length == 0) {
            System.out.println("  (no products found)");
            return;
        }
        for (int i = 0; i < products.length; i++) {
            if (products[i] != null) System.out.println("  " + format(products[i]));
        }
    }

    private String format(Product p) {
        String line = "ID " + p.getProductId() + " | " + p.getName()
                + " | " + p.getCategory() + " | price " + p.getPrice()
                + " | stock " + p.getStock();
        if (p.getStock() == 0) line += "  [OUT OF STOCK]";
        return line;
    }
}
