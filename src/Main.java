import javax.swing.SwingUtilities;
import java.time.LocalDate;

/** Starts the program with a few sample exams. */
public class Main {
    public static void main(String[] args) throws Exception {
        ExamManager manager = new ExamManager();
        LocalDate today = LocalDate.now();
        manager.addExam("CS3009", "Software Design and Analysis", today.plusDays(5).toString(),
                "09:00", "12:00", "H1", "Dr. Ayesha", "35");
        manager.addExam("CS2005", "Database Systems", today.plusDays(6).toString(),
                "09:00", "12:00", "H2", "Mr. Bilal", "28");
        SwingUtilities.invokeLater(() -> new MainFrame(manager).setVisible(true));
    }
}
