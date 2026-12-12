package structures.hashtable;

public class ProductIdGenerator {
    private static int nextId = 1001;

    public static int generateId() {
        return nextId++;
    }
}