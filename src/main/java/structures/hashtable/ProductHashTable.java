package structures.hashtable;

import models.Product;

public class ProductHashTable {
    public static final int BUCKET_COUNT = 11;

    private final HashNode[] table;
    private int totalProducts;

    public ProductHashTable() {
        this.table = new HashNode[BUCKET_COUNT];
        this.totalProducts = 0;
    }

    private int hash(int productId) {
        return Math.floorMod(productId, BUCKET_COUNT);
    }

    public boolean insert(Product product) {
        if (product == null) {
            return false;
        }

        int id = product.getProductId();
        int bucketIndex = hash(id);
        HashNode curr = table[bucketIndex];

        while (curr != null) {
            if (curr.productId == id) {
                curr.product = product;
                return true;
            }
            curr = curr.next;
        }

        table[bucketIndex] = new HashNode(id, product, table[bucketIndex]);
        totalProducts++;
        return true;
    }

    public Product lookup(int productId) {
        int bucketIndex = hash(productId);
        HashNode curr = table[bucketIndex];

        while (curr != null) {
            if (curr.productId == productId) {
                return curr.product;
            }
            curr = curr.next;
        }

        return null;
    }

    public Product delete(int productId) {
        int bucketIndex = hash(productId);
        HashNode curr = table[bucketIndex];
        HashNode prev = null;

        while (curr != null) {
            if (curr.productId == productId) {
                Product removed = curr.product;
                if (prev == null) {
                    table[bucketIndex] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                totalProducts--;
                return removed;
            }
            prev = curr;
            curr = curr.next;
        }

        return null;
    }

    public int count() {
        return totalProducts;
    }

    public void display() {
        System.out.println("Total products: " + totalProducts);
        for (int i = 0; i < BUCKET_COUNT; i++) {
            System.out.print("[" + i + "] -> ");
            HashNode curr = table[i];
            if (curr == null) {
                System.out.println("null");
                continue;
            }
            while (curr != null) {
                System.out.print("(ID=" + curr.productId + ", " + curr.product + ")");
                if (curr.next != null) {
                    System.out.print(" -> ");
                }
                curr = curr.next;
            }
            System.out.println();
        }
    }
}
