/** Standalone test for RecentStack - run: javac RecentStack.java RecentStackTest.java && java RecentStackTest */
public class RecentStackTest {
    static int failed = 0;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) failed++;
    }
    public static void main(String[] a) {
        RecentStack s = new RecentStack();
        check("empty at start", s.isEmpty() && s.count() == 0);
        check("pop on empty = -1", s.pop() == -1);
        check("peek on empty = -1", s.peek() == -1);

        for (int i = 0; i < 10; i++) s.push(1001 + i);
        check("full at 10", s.isFull() && s.count() == 10);
        check("peek = newest", s.peek() == 1010);
        check("getAt(0)=newest, getAt(9)=oldest", s.getAt(0) == 1010 && s.getAt(9) == 1001);

        s.push(2000); // overflow: clear first, then push
        check("overflow clears then pushes", s.count() == 1 && s.peek() == 2000);

        s.push(2001);
        check("pop returns newest", s.pop() == 2001 && s.count() == 1);
        s.display();
        System.out.println(failed == 0 ? "ALL PASSED" : failed + " FAILED");
    }
}
