/**
 * Member 08 - Recent history stack (array based).
 * Stores product IDs only (not Product objects), so deleted products
 * can be skipped later by the service when the ID no longer resolves.
 */
public class RecentStack {

    public static final int CAPACITY = 10;
    private static final int EMPTY = -1; // product IDs start at 1001, so -1 is safe

    private final int[] data = new int[CAPACITY];
    private int top = -1;

    public boolean isEmpty() { return top == -1; }

    public boolean isFull() { return top == CAPACITY - 1; }

    public int count() { return top + 1; }

    /** If the stack is full, clear the history first, then push. */
    public void push(int productId) {
        if (isFull()) {
            clear();
        }
        data[++top] = productId;
    }

    /** Removes and returns the newest ID, or -1 if empty. */
    public int pop() {
        if (isEmpty()) return EMPTY;
        return data[top--];
    }

    /** Returns the newest ID without removing it, or -1 if empty. */
    public int peek() {
        if (isEmpty()) return EMPTY;
        return data[top];
    }

    /** Read-only access: index 0 = newest, count()-1 = oldest. Returns -1 if out of range. */
    public int getAt(int indexFromNewest) {
        if (indexFromNewest < 0 || indexFromNewest >= count()) return EMPTY;
        return data[top - indexFromNewest];
    }

    public void clear() { top = -1; }

    /** Shows raw IDs, newest first. */
    public void display() {
        if (isEmpty()) {
            System.out.println("Recent history is empty.");
            return;
        }
        System.out.println("Recent history (newest first), " + count() + "/" + CAPACITY + ":");
        for (int i = 0; i < count(); i++) {
            System.out.println("  " + (i + 1) + ". Product ID " + getAt(i));
        }
    }
}
