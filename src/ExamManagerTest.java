/** Quick checks without a window. Run: java -cp out ExamManagerTest */
public class ExamManagerTest {
    static int failed = 0;
    interface Action { void run() throws Exception; }
    static void ok(String name, Action a) { try { a.run(); System.out.println("PASS " + name); } catch (Exception e) { failed++; System.out.println("FAIL " + name + ": " + e.getMessage()); } }
    static void bad(String name, Action a) { try { a.run(); failed++; System.out.println("FAIL " + name); } catch (ValidationException e) { System.out.println("PASS " + name); } catch (Exception e) { failed++; System.out.println("FAIL " + name + " " + e); } }

    public static void main(String[] args) throws Exception {
        ExamManager m = new ExamManager();
        String d = java.time.LocalDate.now().plusDays(10).toString();
        ok("add valid exam", () -> m.addExam("CS3009", "SDA", d, "09:00", "12:00", "H1", "Ali", "30"));
        bad("impossible date 2027-02-45", () -> m.addExam("CS1001", "X", "2027-02-45", "09:00", "12:00", "H2", "Bob", "10"));
        bad("past date", () -> m.addExam("CS1001", "X", "2020-01-01", "09:00", "12:00", "H2", "Bob", "10"));
        bad("bad time 25:00", () -> m.addExam("CS1001", "X", d, "25:00", "26:00", "H2", "Bob", "10"));
        bad("start after end", () -> m.addExam("CS1001", "X", d, "12:00", "09:00", "H2", "Bob", "10"));
        bad("empty name", () -> m.addExam("CS1001", " ", d, "09:00", "12:00", "H2", "Bob", "10"));
        bad("students not a number", () -> m.addExam("CS1001", "X", d, "09:00", "12:00", "H2", "Bob", "abc"));
        bad("hall too small", () -> m.addExam("CS1001", "X", d, "09:00", "12:00", "H3", "Bob", "25"));
        bad("hall clash", () -> m.addExam("CS1001", "X", d, "10:00", "11:00", "H1", "Bob", "10"));
        bad("invigilator clash", () -> m.addExam("CS1001", "X", d, "10:00", "11:00", "H2", "ali", "10"));
        bad("duplicate course", () -> m.addExam("CS3009", "SDA", d, "13:00", "14:00", "H2", "Bob", "10"));
        ok("update exam", () -> m.updateExam(1, "CS3009", "SDA", d, "10:00", "13:00", "H1", "Ali", "30"));
        ok("seating list has 30 lines", () -> { if (m.seatingList(1).size() != 30) throw new Exception("wrong size"); });
        ok("delete exam", () -> m.deleteExam(1));
        bad("delete missing exam", () -> m.deleteExam(1));
        ok("log has 3 entries", () -> { if (m.getLog().size() != 3) throw new Exception("log=" + m.getLog().size()); });
        System.out.println(failed == 0 ? "ALL PASSED" : failed + " FAILED");
    }
}
