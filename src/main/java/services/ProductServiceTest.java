package services;

import models.Product;
import models.structures.bst.BSTNode;
import models.structures.bst.ProductBST;
import structures.hashtable.ProductHashTable;

/** Module test for ProductService (plain Java, no frameworks). */
public class ProductServiceTest {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (ok) passed++; else failed++;
    }

    static boolean throwsOn(Runnable r) {
        try {
            r.run();
            return false;
        } catch (RuntimeException e) {
            System.out.println("     -> " + e.getMessage());
            return true;
        }
    }

    static String inorderIds(BSTNode node) {
        if (node == null) return "";
        String left = inorderIds(node.getLeft());
        String mid = node.getProduct().getPrice() + ":" + node.getProduct().getProductId();
        String right = inorderIds(node.getRight());
        String result = left.isEmpty() ? mid : left + " " + mid;
        return right.isEmpty() ? result : result + " " + right;
    }

    public static void main(String[] args) {
        ProductBST bst = new ProductBST();
        ProductHashTable ht = new ProductHashTable();
        int[] inCart = { -1 };
        int[] inOrder = { -1 };

        ProductService svc = new ProductService(
                bst, ht,
                id -> id == inCart[0],
                id -> id == inOrder[0]
        );

        // add
        Product a = svc.addProduct("Mouse", "Accessories", 300, 10);
        Product b = svc.addProduct("Keyboard", "Accessories", 300, 5);   // equal price
        Product c = svc.addProduct("Monitor", "Displays", 2000, 0);      // zero stock allowed
        check("IDs start at 1001 and increase", a.getProductId() == 1001 && b.getProductId() == 1002 && c.getProductId() == 1003);
        check("both structures synchronized after add", bst.size() == 3 && svc.count() == 3);
        check("equal prices ordered by ID", inorderIds(bst.getRoot()).equals("300:1001 300:1002 2000:1003"));

        // invalid add leaves state and does not burn an ID
        check("reject price 0", throwsOn(() -> svc.addProduct("X", "Y", 0, 1)));
        check("reject negative stock", throwsOn(() -> svc.addProduct("X", "Y", 5, -1)));
        check("reject empty name", throwsOn(() -> svc.addProduct("  ", "Y", 5, 1)));
        check("state unchanged after invalid adds", bst.size() == 3 && svc.count() == 3);
        check("rejected adds did not consume IDs", svc.addProduct("Cable", "Accessories", 50, 3).getProductId() == 1004);

        // update price: BST reordered, hash table sees updated price
        svc.updatePrice(1003, 100);
        check("price update re-sorts BST", inorderIds(bst.getRoot()).equals("50:1004 100:1003 300:1001 300:1002"));
        check("hash table updated to new price", ht.lookup(1003).getPrice() == 100);
        check("tree size unchanged after price update", bst.size() == 4);
        check("reject price update to 0", throwsOn(() -> svc.updatePrice(1003, 0)));
        check("reject price update, unknown id", throwsOn(() -> svc.updatePrice(9999, 10)));
        check("failed update leaves price", ht.lookup(1003).getPrice() == 100 && bst.size() == 4);
        svc.updatePrice(1003, 100);
        check("same-price update is a no-op", bst.size() == 4);

        // update stock
        svc.updateStock(1001, 0);
        check("stock can be set to zero", a.getStock() == 0);
        check("reject negative stock update", throwsOn(() -> svc.updateStock(1001, -3)) && a.getStock() == 0);

        // remove
        inCart[0] = 1001;
        inOrder[0] = 1002;
        check("reject removal: in cart", throwsOn(() -> svc.removeProduct(1001)));
        check("reject removal: in pending order", throwsOn(() -> svc.removeProduct(1002)));
        check("rejected removals changed nothing", bst.size() == 4 && svc.count() == 4);
        svc.removeProduct(1004);
        check("removal deletes from BST and hash", bst.size() == 3 && svc.count() == 3 && ht.lookup(1004) == null);
        check("remove unknown id rejected", throwsOn(() -> svc.removeProduct(1004)));
        check("deleted IDs are never reused", svc.addProduct("Webcam", "Accessories", 400, 2).getProductId() == 1005);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
