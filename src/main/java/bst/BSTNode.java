package bst;

import models.Product;

public class BSTNode {
    protected Product product;
    protected BSTNode left;
    protected BSTNode right;

    public BSTNode(Product product) {
        this.product = product;
    }
}