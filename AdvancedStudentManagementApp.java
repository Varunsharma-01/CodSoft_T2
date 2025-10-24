import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdvancedStudentManagementApp extends JFrame {
    private StudentManagementSystem sms = new StudentManagementSystem();
    private JTable table;
    private DefaultTableModel model;

    private JScrollPane scrollPane; // 👈 make it class-level
    private Component component;

    public AdvancedStudentManagementApp() {
        setTitle("🎓 Student Management System");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(230, 230, 230)); // Light gray background

        // 🔹 Title Bar
        JLabel title = new JLabel("Student Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(51, 102, 204)); // Darker blue
        titlePanel.add(title);
        add(titlePanel, BorderLayout.NORTH);

        // 🔹 Left Panel (Menu)
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new GridLayout(6, 1, 10, 10));
        leftPanel.setBackground(new Color(240, 240, 240)); // Light gray
        leftPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addBtn = createButton("➕ Add Student");
        JButton editBtn = createButton("✏ Edit Student");
        JButton removeBtn = createButton("🗑 Remove Student");
        JButton searchBtn = createButton("🔍 Search Student");
        JButton showAllBtn = createButton("📋 Show All");
        JButton exitBtn = createButton("🚪 Exit");

        component = leftPanel.add(addBtn);
        leftPanel.add(editBtn);
        leftPanel.add(removeBtn);
        leftPanel.add(searchBtn);
        leftPanel.add(showAllBtn);
        leftPanel.add(exitBtn);

        add(leftPanel, BorderLayout.WEST);

        // 🔹 Table in Center
        model = new DefaultTableModel(new String[] { "Roll No", "Name", "Grade" }, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(Color.DARK_GRAY);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        scrollPane.setVisible(false);

        refreshTable();

        // 🔹 Button Actions
        addBtn.addActionListener(_ -> addStudent());
        editBtn.addActionListener(_ -> editStudent());
        removeBtn.addActionListener(_ -> removeStudent());
        searchBtn.addActionListener(_ -> searchStudent());
        showAllBtn.addActionListener(_ -> {
            refreshTable();
            scrollPane.setVisible(true); // 👈 show only when pressed
        });
        exitBtn.addActionListener(_ -> System.exit(0));
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(26, 113, 222));
        btn.setForeground(Color.DARK_GRAY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 111, 208));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(66, 133, 244));
            }
        });
        return btn;
    }

    private void addStudent() {
        JTextField nameField = new JTextField();
        JTextField rollField = new JTextField();
        JTextField gradeField = new JTextField();

        Object[] input = {
                "Name:", nameField,
                "Roll No:", rollField,
                "Grade:", gradeField
        };

        int option = JOptionPane.showConfirmDialog(this, input, "Add New Student", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                int roll = Integer.parseInt(rollField.getText().trim());
                String grade = gradeField.getText().trim();

                if (name.isEmpty() || grade.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required!");
                    return;
                }
                if (sms.searchStudent(roll) != null) {
                    JOptionPane.showMessageDialog(this, "Roll number already exists!");
                    return;
                }

                sms.addStudent(new Student(name, roll, grade));
                refreshTable();
                JOptionPane.showMessageDialog(this, "Student added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid roll number!");
            }
        }
    }

    private void editStudent() {
        String rollStr = JOptionPane.showInputDialog(this, "Enter Roll No to edit:");
        if (rollStr == null)
            return;

        try {
            int roll = Integer.parseInt(rollStr.trim());
            Student s = sms.searchStudent(roll);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Student not found!");
                return;
            }

            JTextField nameField = new JTextField(s.getName());
            JTextField gradeField = new JTextField(s.getGrade());

            Object[] input = { "Name:", nameField, "Grade:", gradeField };

            int option = JOptionPane.showConfirmDialog(this, input, "Edit Student", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                sms.editStudent(roll, nameField.getText().trim(), gradeField.getText().trim());
                refreshTable();
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid roll number!");
        }
    }

    private void removeStudent() {
        String rollStr = JOptionPane.showInputDialog(this, "Enter Roll No to remove:");
        if (rollStr == null)
            return;

        try {
            int roll = Integer.parseInt(rollStr.trim());
            sms.removeStudent(roll);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Student removed!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid roll number!");
        }
    }

    private void searchStudent() {
        String rollStr = JOptionPane.showInputDialog(this, "Enter Roll No to search:");
        if (rollStr == null)
            return;

        try {
            int roll = Integer.parseInt(rollStr.trim());
            Student s = sms.searchStudent(roll);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Student not found!");
            } else {
                JOptionPane.showMessageDialog(this, s.toString(), "Student Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid roll number!");
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Student s : sms.getAllStudents()) {
            model.addRow(new Object[] { s.getRollNumber(), s.getName(), s.getGrade() });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedStudentManagementApp().setVisible(true));
    }
}
