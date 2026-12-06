import java.time.LocalDate;
import java.time.LocalTime;

/** One exam paper. This is the main record we create, read, update and delete. */
public class Exam {
    private int id;
    private String courseCode;
    private String courseName;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;
    private String hall;
    private String invigilator;
    private int studentCount;

    public Exam(int id, String courseCode, String courseName, LocalDate date, LocalTime start,
                LocalTime end, String hall, String invigilator, int studentCount) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.date = date;
        this.start = start;
        this.end = end;
        this.hall = hall;
        this.invigilator = invigilator;
        this.studentCount = studentCount;
    }

    /** True if both exams are on the same day and their times overlap. */
    public boolean overlaps(Exam other) {
        return date.equals(other.date) && start.isBefore(other.end) && other.start.isBefore(end);
    }

    public int getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public String getHall() { return hall; }
    public String getInvigilator() { return invigilator; }
    public int getStudentCount() { return studentCount; }

    @Override
    public String toString() { return courseCode + " on " + date + " " + start + "-" + end + " in " + hall; }
}
