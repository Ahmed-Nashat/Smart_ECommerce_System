package structures.hashtable;

import models.Product;

public class ProductHashTable {
    private static final int BUCKETS = 11;
    private HashNode[] table;
    private int size;

    public ProductHashTable() {
        table = new HashNode[BUCKETS];
        size = 0;
    }

    private int getHash(int productId) {
        return Math.abs(productId) % BUCKETS;
    }

    public void insert(Product product) {
        int index = getHash(product.getProductId());
        HashNode newNode = new HashNode(product);
        
        if (table[index] == null) {
            table[index] = newNode;
        } else {
            HashNode current = table[index];
            while (current.next != null) {
                if (current.product.getProductId() == product.getProductId()) {
                    current.product = product; 
                    return;
                }
                current = current.next;
            }
            if (current.product.getProductId() == product.getProductId()) {
                current.product = product;
                return;
            }
            current.next = newNode;
        }
        size++;
    }

    public Product lookup(int productId) {
        int index = getHash(productId);
        HashNode current = table[index];
        
        while (current != null) {
            if (current.product.getProductId() == productId) {
                return current.product;
            }
            current = current.next;
        }
        return null;
    }

    public boolean delete(int productId) {
        int index = getHash(productId);
        HashNode current = table[index];
        HashNode previous = null;

        while (current != null) {
            if (current.product.getProductId() == productId) {
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int count() {
        return size;
    }

    public void display() {
        for (int i = 0; i < BUCKETS; i++) {
            System.out.print("Bucket " + i + ": ");
            HashNode current = table[i];
            if (current == null) {
                System.out.println("Empty");
            } else {
                while (current != null) {
                    System.out.print("[" + current.product.getProductId() + " - " + current.product.getName() + "] -> ");
                    current = current.next;
                }
                System.out.println("null");
            }
        }
    }
}