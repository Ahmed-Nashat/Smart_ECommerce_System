package bst;

import models.Product;

public class BSTNode {
    public Product product;
    public BSTNode left;
    public BSTNode right;

    public BSTNode(Product product) {
        this.product = product;
    }
}