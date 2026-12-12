package structures.stack;

public class RecentStack {

    public static final int CAPACITY = 10;
    private static final int EMPTY = -1;

    private final int[] data = new int[CAPACITY];
    private int top = -1;

    public boolean isEmpty() { return top == -1; }

    public boolean isFull() { return top == CAPACITY - 1; }

    public int count() { return top + 1; }

    public void push(int productId) {
        if (isFull()) {
            clear();
        }
        data[++top] = productId;
    }

    public int pop() {
        if (isEmpty()) return EMPTY;
        return data[top--];
    }

    public int peek() {
        if (isEmpty()) return EMPTY;
        return data[top];
    }

    public int getAt(int indexFromNewest) {
        if (indexFromNewest < 0 || indexFromNewest >= count()) return EMPTY;
        return data[top - indexFromNewest];
    }

    public void clear() { top = -1; }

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
