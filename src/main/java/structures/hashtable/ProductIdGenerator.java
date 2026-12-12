package structures.hashtable;

public class ProductIdGenerator {
    public static final int START_ID = 1001;
    private int currentId;

    public ProductIdGenerator() {
        this.currentId = START_ID;
    }

    public int nextId() {
        int id = currentId;
        currentId++;
        return id;
    }
}
