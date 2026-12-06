import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

/** The window. It only reads the form and shows results; the rules are in ExamManager. */
public class MainFrame extends JFrame {
    private final ExamManager manager;

    private final JTextField codeField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField startField = new JTextField();
    private final JTextField endField = new JTextField();
    private final JComboBox<String> hallBox = new JComboBox<>();
    private final JTextField invigilatorField = new JTextField();
    private final JTextField studentsField = new JTextField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Course", "Name", "Date", "Start", "End", "Hall", "Invigilator", "Students"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea logArea = new JTextArea(5, 40);

    public MainFrame(ExamManager manager) {
        super("Exam Scheduling and Seat Allocation System");
        this.manager = manager;
        for (String hall : manager.getHallNames()) hallBox.addItem(hall);

        // form: 4 rows x 4 columns (label, field, label, field)
        JPanel form = new JPanel(new GridLayout(4, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Exam details"));
        form.add(new JLabel("Course code (e.g. CS3009):")); form.add(codeField);
        form.add(new JLabel("Course name:"));               form.add(nameField);
        form.add(new JLabel("Date (yyyy-MM-dd):"));         form.add(dateField);
        form.add(new JLabel("Hall:"));                      form.add(hallBox);
        form.add(new JLabel("Start time (HH:mm):"));        form.add(startField);
        form.add(new JLabel("End time (HH:mm):"));          form.add(endField);
        form.add(new JLabel("Invigilator name:"));          form.add(invigilatorField);
        form.add(new JLabel("Number of students:"));        form.add(studentsField);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear form");
        JButton seatButton = new JButton("Show seating list");
        JPanel buttons = new JPanel();
        buttons.add(addButton); buttons.add(updateButton); buttons.add(deleteButton);
        buttons.add(clearButton); buttons.add(seatButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        logArea.setEditable(false);
        JScrollPane logPane = new JScrollPane(logArea);
        logPane.setBorder(BorderFactory.createTitledBorder("Change log"));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(logPane, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());
        seatButton.addActionListener(e -> onShowSeating());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        refresh();
    }

    private void onAdd() {
        try {
            manager.addExam(codeField.getText(), nameField.getText(), dateField.getText(),
                    startField.getText(), endField.getText(), (String) hallBox.getSelectedItem(),
                    invigilatorField.getText(), studentsField.getText());
            clearForm();
            refresh();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void onUpdate() {
        int id = selectedId();
        if (id < 0) { showError("Select an exam in the table first."); return; }
        try {
            manager.updateExam(id, codeField.getText(), nameField.getText(), dateField.getText(),
                    startField.getText(), endField.getText(), (String) hallBox.getSelectedItem(),
                    invigilatorField.getText(), studentsField.getText());
            refresh();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        int id = selectedId();
        if (id < 0) { showError("Select an exam in the table first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this exam?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteExam(id);
            clearForm();
            refresh();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void onShowSeating() {
        int id = selectedId();
        if (id < 0) { showError("Select an exam in the table first."); return; }
        try {
            List<String> lines = manager.seatingList(id);
            JTextArea area = new JTextArea(String.join("\n", lines), 15, 30);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Seating list",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        codeField.setText(tableModel.getValueAt(row, 1).toString());
        nameField.setText(tableModel.getValueAt(row, 2).toString());
        dateField.setText(tableModel.getValueAt(row, 3).toString());
        startField.setText(tableModel.getValueAt(row, 4).toString());
        endField.setText(tableModel.getValueAt(row, 5).toString());
        hallBox.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        invigilatorField.setText(tableModel.getValueAt(row, 7).toString());
        studentsField.setText(tableModel.getValueAt(row, 8).toString());
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) tableModel.getValueAt(row, 0);
    }

    private void clearForm() {
        codeField.setText(""); nameField.setText(""); dateField.setText("");
        startField.setText(""); endField.setText(""); invigilatorField.setText("");
        studentsField.setText(""); hallBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (Exam e : manager.getAllExams()) {
            tableModel.addRow(new Object[]{e.getId(), e.getCourseCode(), e.getCourseName(), e.getDate(),
                    e.getStart(), e.getEnd(), e.getHall(), e.getInvigilator(), e.getStudentCount()});
        }
        logArea.setText(String.join("\n", manager.getLog()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot save", JOptionPane.ERROR_MESSAGE);
    }
}
