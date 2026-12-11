package structures.bst;

import models.Product;

public class BSTSearch {
    private BSTNode root;

    public BSTSearch(BSTNode root) {
        this.root = root;
    }

    public Product[] searchPrice(int price) {
        Product[] tempResults = new Product[getSize(root)];
        int[] count = {0};
        searchPriceHelper(root, price, tempResults, count);
        
        Product[] finalResults = new Product[count[0]];
        for (int i = 0; i < count[0]; i++) {
            finalResults[i] = tempResults[i];
        }
        return finalResults;
    }

    private void searchPriceHelper(BSTNode node, int price, Product[] results, int[] count) {
        if (node == null) return;
        if (node.product.getPrice() == price) {
            results[count[0]++] = node.product;
            searchPriceHelper(node.left, price, results, count);
            searchPriceHelper(node.right, price, results, count);
        } else if (price < node.product.getPrice()) {
            searchPriceHelper(node.left, price, results, count);
        } else {
            searchPriceHelper(node.right, price, results, count);
        }
    }

    public Product[] searchRange(int min, int max) {
        Product[] tempResults = new Product[getSize(root)];
        int[] count = {0};
        searchRangeHelper(root, min, max, tempResults, count);
        
        Product[] finalResults = new Product[count[0]];
        for (int i = 0; i < count[0]; i++) {
            finalResults[i] = tempResults[i];
        }
        return finalResults;
    }

    private void searchRangeHelper(BSTNode node, int min, int max, Product[] results, int[] count) {
        if (node == null) return;
        int currentPrice = node.product.getPrice();
        if (currentPrice >= min && currentPrice <= max) {
            results[count[0]++] = node.product;
            searchRangeHelper(node.left, min, max, results, count);
            searchRangeHelper(node.right, min, max, results, count);
        } else if (currentPrice > max) {
            searchRangeHelper(node.left, min, max, results, count);
        } else if (currentPrice < min) {
            searchRangeHelper(node.right, min, max, results, count);
        }
    }

    public Product findClosest(int budget) {
        BSTNode current = root;
        Product closest = null;
        int minDiff = Integer.MAX_VALUE;

        while (current != null) {
            int currentPrice = current.product.getPrice();
            int diff = Math.abs(currentPrice - budget);

            if (closest == null || 
                diff < minDiff || 
                (diff == minDiff && currentPrice < closest.getPrice()) ||
                (diff == minDiff && currentPrice == closest.getPrice() && current.product.getProductId() < closest.getProductId())) {
                minDiff = diff;
                closest = current.product;
            }

            if (budget < currentPrice) {
                current = current.left;
            } else if (budget > currentPrice) {
                current = current.right;
            } else {
                break;
            }
        }
        return closest;
    }

    public Product[] topKCheapest(int k) {
        if (k <= 0) return new Product[0];
        int actualK = Math.min(k, getSize(root)); 
        Product[] results = new Product[actualK];
        int[] count = {0};
        topKCheapestHelper(root, actualK, results, count);
        return results;
    }

    private void topKCheapestHelper(BSTNode node, int k, Product[] results, int[] count) {
        if (node == null || count[0] >= k) return;
        topKCheapestHelper(node.left, k, results, count);
        if (count[0] < k) results[count[0]++] = node.product;
        topKCheapestHelper(node.right, k, results, count);
    }

    public Product[] topKExpensive(int k) {
        if (k <= 0) return new Product[0];
        int actualK = Math.min(k, getSize(root)); 
        Product[] results = new Product[actualK];
        int[] count = {0};
        topKExpensiveHelper(root, actualK, results, count);
        return results;
    }

    private void topKExpensiveHelper(BSTNode node, int k, Product[] results, int[] count) {
        if (node == null || count[0] >= k) return;
        topKExpensiveHelper(node.right, k, results, count);
        if (count[0] < k) results[count[0]++] = node.product;
        topKExpensiveHelper(node.left, k, results, count);
    }

    private int getSize(BSTNode node) {
        if (node == null) return 0;
        return 1 + getSize(node.left) + getSize(node.right);
    }
}