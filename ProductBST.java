import models.Product;

/**
 * Binary search tree of products, ordered by price and then by productId.
 * Do not change the price or ID of a product while it is in the tree.
 * To reprice one: delete it, change the price, then insert it again.
 */
public class ProductBST {
    private BSTNode root;

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Inserts the product.
     * Returns false if it is null or the same (price, productId) is already present.
     */
    public boolean insert(Product product) {
        if (product == null) {
            return false;
        }
        if (root == null) {
            root = new BSTNode(product);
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
                    return true;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new BSTNode(product);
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
        if (product == null) {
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

        // Two children: move the in-order successor's product reference up,
        // then remove the successor node, which has no left child.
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

        // Leaf or one child: link the parent straight to the child (or null).
        BSTNode child = current.left != null ? current.left : current.right;
        if (parent == null) {
            root = child;
        } else if (parent.left == current) {
            parent.left = child;
        } else {
            parent.right = child;
        }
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

    private static int compare(Product a, Product b) {
        int byPrice = Double.compare(a.getPrice(), b.getPrice());
        if (byPrice != 0) {
            return byPrice;
        }
        return Integer.compare(a.getProductId(), b.getProductId());
    }
}