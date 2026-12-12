package structures.hashtable;

import models.Product;

public class HashNode {
    public Product product;
    public HashNode next;

    public HashNode(Product product) {
        this.product = product;
        this.next = null;
    }
}