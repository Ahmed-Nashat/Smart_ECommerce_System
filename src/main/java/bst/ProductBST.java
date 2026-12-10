package bst;

import models.Product;

/**
 * Binary search tree of products, ordered by price (ascending) and then by productId (ascending).
 * Do not change the price or ID of a product while it is in the tree.
 * To reprice one: delete it, update the price, then insert it again.
 */
public class ProductBST {
    private BSTNode root;
    private int size;

    public boolean isEmpty() {
        return root == null;
    }

    public int size() {
        return size;
    }

    public BSTNode getRoot() {
        return root;
    }

    /**
     * Inserts the product.
     * Returns false if it is null or a product with the same (price, productId) is already present.
     */
    public boolean insert(Product product) {
        if (product == null) {
            return false;
        }
        if (root == null) {
            root = new BSTNode(product);
            size++;
            return true;
        }

        BSTNode current = root;
        while (true) {
            int order = compare(product, current.product);
            if (order == 0) {
                return false;
            }
            if (order < 0) {
                if (current.left == null) {
                    current.left = new BSTNode(product);
                    size++;
                    return true;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new BSTNode(product);
                    size++;
                    return true;
                }
                current = current.right;
            }
        }
    }

    /**
     * Deletes the entry with the same price and productId as the argument.
     * Returns false if it is null or not found.
     */
    public boolean delete(Product product) {
        if (product == null || root == null) {
            return false;
        }

        BSTNode parent = null;
        BSTNode current = root;
        while (current != null) {
            int order = compare(product, current.product);
            if (order == 0) {
                break;
            }
            parent = current;
            current = order < 0 ? current.left : current.right;
        }
        if (current == null) {
            return false;
        }

        // Two children: replace product with in-order successor's product,
        // then unlink the successor node (which has at most a right child).
        if (current.left != null && current.right != null) {
            BSTNode successorParent = current;
            BSTNode successor = current.right;
            while (successor.left != null) {
                successorParent = successor;
                successor = successor.left;
            }
            current.product = successor.product;
            parent = successorParent;
            current = successor;
        }

        // Leaf or one child: attach child directly to parent (or root).
        BSTNode child = current.left != null ? current.left : current.right;
        if (parent == null) {
            root = child;
        } else if (parent.left == current) {
            parent.left = child;
        } else {
            parent.right = child;
        }

        size--;
        return true;
    }

    /** Returns the cheapest product (smallest ID on a tie), or null if the tree is empty. */
    public Product findMin() {
        if (root == null) {
            return null;
        }
        BSTNode current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.product;
    }

    /** Returns the most expensive product (largest ID on a tie), or null if the tree is empty. */
    public Product findMax() {
        if (root == null) {
            return null;
        }
        BSTNode current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.product;
    }

    public static int compare(Product a, Product b) {
        int byPrice = Integer.compare(a.getPrice(), b.getPrice());
        if (byPrice != 0) {
            return byPrice;
        }
        return Integer.compare(a.getProductId(), b.getProductId());
    }
    /**
     * Stores the matching node's Product reference, deletes it from the tree,
     * updates its price, and inserts it again so insert() orders it properly.
     * Returns false if target is null, not found, or newPrice is invalid.
     */
    public boolean updateProductPrice(Product target, int newPrice) {
        if (target == null || newPrice <= 0) {
            return false;
        }

        BSTNode nodeToEdit = findNode(target);
        if (nodeToEdit == null) {
            return false;
        }

        // 1. Store the node's product data and current price
        Product product = nodeToEdit.product;
        int previousPrice = product.getPrice();

        // 2. Remove the node from its old position
        if (!delete(product)) {
            return false;
        }

        // 3. Apply the new price and re-insert using insert()'s ordering logic
        product.updatePrice(newPrice);
        if (!insert(product)) {
            // Roll back if reinsertion fails
            product.updatePrice(previousPrice);
            insert(product);
            return false;
        }

        return true;
    }

    private BSTNode findNode(Product target) {
        BSTNode current = root;
        while (current != null) {
            int order = compare(target, current.product);
            if (order == 0) {
                return current;
            }
            current = order < 0 ? current.left : current.right;
        }
        return null;
    }
}