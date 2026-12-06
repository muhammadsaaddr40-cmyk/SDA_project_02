import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All the logic of the system: CRUD on exams, clash checking, seat allocation and the change log. */
public class ExamManager {
    private final List<Exam> exams = new ArrayList<>();
    private final Map<String, Integer> hallCapacity = new LinkedHashMap<>(); // hall name -> seats
    private final List<String> log = new ArrayList<>();
    private int nextId = 1;

    public ExamManager() {
        hallCapacity.put("H1", 40);
        hallCapacity.put("H2", 30);
        hallCapacity.put("H3", 20);
    }

    // ---------- CREATE ----------
    public void addExam(String code, String name, String date, String start, String end,
                        String hall, String invigilator, String students) throws ValidationException {
        Exam exam = buildExam(nextId, code, name, date, start, end, hall, invigilator, students);
        exams.add(exam);
        nextId++;
        log.add("ADDED   " + exam);
    }

    // ---------- READ ----------
    public List<Exam> getAllExams() { return exams; }

    public List<String> getHallNames() { return new ArrayList<>(hallCapacity.keySet()); }

    public List<String> getLog() { return log; }

    // ---------- UPDATE ----------
    public void updateExam(int id, String code, String name, String date, String start, String end,
                           String hall, String invigilator, String students) throws ValidationException {
        Exam updated = buildExam(id, code, name, date, start, end, hall, invigilator, students);
        for (int i = 0; i < exams.size(); i++) {
            if (exams.get(i).getId() == id) {
                log.add("CHANGED " + exams.get(i) + "  -->  " + updated);
                exams.set(i, updated);
                return;
            }
        }
        throw new ValidationException("Exam not found.");
    }

    // ---------- DELETE ----------
    public void deleteExam(int id) throws ValidationException {
        for (Exam e : exams) {
            if (e.getId() == id) {
                exams.remove(e);
                log.add("DELETED " + e);
                return;
            }
        }
        throw new ValidationException("Exam not found.");
    }

    // ---------- SEAT ALLOCATION ----------
    /** Gives each student of the exam one seat number: roll 1 gets seat 1, and so on. */
    public List<String> seatingList(int id) throws ValidationException {
        for (Exam e : exams) {
            if (e.getId() == id) {
                List<String> lines = new ArrayList<>();
                for (int seat = 1; seat <= e.getStudentCount(); seat++) {
                    lines.add("Student " + seat + "  ->  Hall " + e.getHall() + ", Seat " + seat);
                }
                return lines;
            }
        }
        throw new ValidationException("Exam not found.");
    }

    // ---------- checking ----------
    /** Validates every field, then checks hall capacity and clashes. Nothing is saved if this fails. */
    private Exam buildExam(int id, String code, String name, String date, String start, String end,
                           String hall, String invigilator, String students) throws ValidationException {
        String courseCode = Validator.requireText(code, "Course code").toUpperCase();
        String courseName = Validator.requireText(name, "Course name");
        LocalDate examDate = Validator.parseDate(date);
        LocalTime startTime = Validator.parseTime(start, "start time");
        LocalTime endTime = Validator.parseTime(end, "end time");
        String invigilatorName = Validator.requireText(invigilator, "Invigilator");
        int studentCount = Validator.parseStudentCount(students);

        if (!startTime.isBefore(endTime)) {
            throw new ValidationException("Start time must be before end time.");
        }
        if (studentCount > hallCapacity.get(hall)) {
            throw new ValidationException("Hall " + hall + " has only " + hallCapacity.get(hall) + " seats.");
        }

        Exam exam = new Exam(id, courseCode, courseName, examDate, startTime, endTime, hall,
                invigilatorName, studentCount);

        for (Exam other : exams) {
            if (other.getId() == id) continue; // do not compare an exam with itself
            if (other.getCourseCode().equals(courseCode)) {
                throw new ValidationException("An exam for " + courseCode + " already exists.");
            }
            if (exam.overlaps(other)) {
                if (other.getHall().equals(hall)) {
                    throw new ValidationException("Clash: hall " + hall + " is already used by "
                            + other.getCourseCode() + " at that time.");
                }
                if (other.getInvigilator().equalsIgnoreCase(invigilatorName)) {
                    throw new ValidationException("Clash: " + invigilatorName + " is already supervising "
                            + other.getCourseCode() + " at that time.");
                }
            }
        }
        return exam;
    }
}
