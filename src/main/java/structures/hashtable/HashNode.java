package structures.hashtable;

import models.Product;

public class HashNode {
    public final int productId;
    public Product product;
    public HashNode next;

    public HashNode(int productId, Product product, HashNode next) {
        this.productId = productId;
        this.product = product;
        this.next = next;
    }
}
