package models.structures.bst;

import models.Product;

public class BSTNode {
    Product product;
    BSTNode left;
    BSTNode right;

    public BSTNode(Product product) {
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }

    public BSTNode getLeft() {
        return left;
    }

    public BSTNode getRight() {
        return right;
    }
}
