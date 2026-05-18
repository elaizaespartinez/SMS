// ===============================
// MainGUI.java (GUI + CONTROLLER)
// ===============================

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

public class MainGUI extends JFrame {

    // Admin components
    private JTextField txtName, txtYear, txtId, txtSection, txtSemester, txtProgram, txtStudentName, txtStudentProgram, txtStudentYear, txtStudentSection, txtStudentSemester;
    private JTable table;
    private DefaultTableModel model;
    private JTable recordsTable;
    private DefaultTableModel recordsModel;
    private JTextField txtCourseName, txtGrade;
    private StudentDAO dao = new StudentDAO();
    private StudentRecordDAO recordDAO = new StudentRecordDAO();
    private User loggedInUser;

    // Define a professional color palette and fonts for a consistent look and feel
    private static final Color COLOR_BACKGROUND = new Color(240, 242, 245);
    private static final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private static final Color COLOR_PRIMARY_HOVER = new Color(0, 105, 217);
    private static final Color COLOR_DANGER = new Color(220, 53, 69);
    private static final Color COLOR_DANGER_HOVER = new Color(200, 35, 51);
    private static final Color COLOR_TEXT_DARK = new Color(33, 37, 41);
    private static final Color COLOR_BORDER = new Color(206, 212, 218);
    private static final Font FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);

    public MainGUI(User user) {
        this.loggedInUser = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BACKGROUND);

        if ("ADMIN".equals(loggedInUser.getRole())) {
            buildAdminUI();
        } else {
            buildUserUI();
        }
        setVisible(true);
    }

    private void buildUserUI() {
        setTitle("Student Portal - " + loggedInUser.getUsername());
        setSize(500, 400);

        Student student = dao.getStudentById(loggedInUser.getUsername());

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(COLOR_BACKGROUND);

        // Add Log Out button
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setBackground(COLOR_BACKGROUND);
        JButton btnLogOut = new JButton("Log Out");
        styleButton(btnLogOut, COLOR_DANGER, COLOR_DANGER_HOVER);
        btnLogOut.addActionListener(e -> logOut());
        southPanel.add(btnLogOut);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        if (student == null) {
            JLabel noDataLabel = new JLabel("Your student data has not been assigned yet. Please contact an administrator.", JLabel.CENTER);
            noDataLabel.setFont(FONT_MAIN);
            mainPanel.add(noDataLabel, BorderLayout.CENTER);
        } else {
            JPanel infoPanel = new JPanel(new GridBagLayout());
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Form fields for student editing
            int gridY = 0;
            addInfoRow(infoPanel, gbc, gridY++, "SR-CODE:", student.getId()); // Non-editable ID

            txtStudentName = new JTextField(student.getName());
            addFormField(infoPanel, gbc, gridY++, "Name:", txtStudentName);

            txtStudentProgram = new JTextField(student.getProgram());
            addFormField(infoPanel, gbc, gridY++, "Program:", txtStudentProgram);

            txtStudentYear = new JTextField(String.valueOf(student.getYear()));
            addFormField(infoPanel, gbc, gridY++, "Year Level:", txtStudentYear);

            txtStudentSection = new JTextField(student.getSection());
            addFormField(infoPanel, gbc, gridY++, "Section:", txtStudentSection);

            txtStudentSemester = new JTextField(student.getSemester());
            addFormField(infoPanel, gbc, gridY++, "Semester:", txtStudentSemester);

            // Update button for the student form
            JButton btnUpdateStudentInfo = new JButton("Update My Info");
            styleButton(btnUpdateStudentInfo, COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
            gbc.gridx = 1;
            gbc.gridy = gridY;
            gbc.anchor = GridBagConstraints.LINE_END;
            infoPanel.add(btnUpdateStudentInfo, gbc);

            btnUpdateStudentInfo.addActionListener(e -> updateStudentInfo());

            // Table for courses and grades
            String[] columnNames = {"Course", "Grade", "TR-CODE (Admin)"};
            DefaultTableModel recordsTableModel = new DefaultTableModel(columnNames, 0);
            recordsTableModel.setColumnIdentifiers(columnNames); // Ensure headers are set
            for (StudentRecord record : student.getRecords()) {
                recordsTableModel.addRow(new Object[]{record.getCourseName(), record.getGrade(), record.getAdminId()});
            }
            JTable studentRecordsTable = new JTable(recordsTableModel);
            styleTable(studentRecordsTable); // Apply the same styling as admin tables
            
            gbc.gridy = gridY + 1; // Position table below the form
            gbc.gridx = 0;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 1.0; // Allow the table to take up vertical space
            infoPanel.add(new JScrollPane(studentRecordsTable), gbc);

            mainPanel.add(infoPanel, BorderLayout.CENTER);
        }

        add(mainPanel);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int y, String labelText, String valueText) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = y;
        gbc.weightx = 1;
        JLabel value = new JLabel(valueText);
        value.setFont(FONT_MAIN);
        panel.add(value, gbc);
    }

    private void buildAdminUI() {
        setTitle("Admin Dashboard - Student Management");
        setSize(1200, 700);

        // Main container with padding
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(COLOR_BACKGROUND);

        // Left panel for the form and buttons
        JPanel formContainer = new JPanel(new BorderLayout(10, 10));
        formContainer.setBackground(COLOR_BACKGROUND);
        formContainer.setPreferredSize(new Dimension(400, 0)); // Set a preferred width for the form area

        // Form panel using GridBagLayout
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Form fields
        int gridY = 0;
        txtId = new JTextField();
        addFormField(formPanel, gbc, gridY++, "ID:", txtId);

        txtName = new JTextField();
        addFormField(formPanel, gbc, gridY++, "Name:", txtName);

        txtProgram = new JTextField();
        addFormField(formPanel, gbc, gridY++, "Program:", txtProgram);

        txtYear = new JTextField();
        addFormField(formPanel, gbc, gridY++, "Year Level:", txtYear);

        txtSection = new JTextField();
        addFormField(formPanel, gbc, gridY++, "Section:", txtSection);

        txtSemester = new JTextField();
        addFormField(formPanel, gbc, gridY++, "Semester:", txtSemester);

        formContainer.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        buttonPanel.setBackground(COLOR_BACKGROUND);
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        styleButton(btnUpdate, COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        styleButton(btnDelete, COLOR_DANGER, COLOR_DANGER_HOVER);
        styleButton(btnClear, COLOR_TEXT_DARK, new Color(80, 85, 90));
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        formContainer.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(formContainer, BorderLayout.WEST);

        // Right panel for the table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Program", "Year", "Section", "Semester"}, 0);
        table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));

        // Panel to hold both student table and records table
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        rightPanel.setBackground(COLOR_BACKGROUND);
        rightPanel.add(scrollPane);

        // Panel for student records
        JPanel recordsPanel = new JPanel(new BorderLayout(10, 10));
        recordsPanel.setBorder(BorderFactory.createTitledBorder("Course & Grade Records"));
        recordsPanel.setBackground(Color.WHITE);
        recordsModel = new DefaultTableModel(new String[]{"Course", "Grade", "Added By Admin"}, 0);
        recordsTable = new JTable(recordsModel);
        styleTable(recordsTable);
        recordsPanel.add(new JScrollPane(recordsTable), BorderLayout.CENTER);

        // Form to add a new record
        JPanel addRecordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRecordPanel.setBackground(Color.WHITE);
        txtCourseName = new JTextField(15);
        txtGrade = new JTextField(5);
        JButton btnAddRecord = new JButton("Add Record");
        JButton btnUpdateRecord = new JButton("Update Record");
        JButton btnDeleteRecord = new JButton("Delete Record");
        styleButton(btnAddRecord, COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        styleButton(btnUpdateRecord, COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
        styleButton(btnDeleteRecord, COLOR_DANGER, COLOR_DANGER_HOVER);
        addRecordPanel.add(new JLabel("Course:"));
        addRecordPanel.add(txtCourseName);
        addRecordPanel.add(new JLabel("Grade:"));
        addRecordPanel.add(txtGrade);
        addRecordPanel.add(btnAddRecord);
        addRecordPanel.add(btnUpdateRecord);
        addRecordPanel.add(btnDeleteRecord);
        recordsPanel.add(addRecordPanel, BorderLayout.SOUTH);
        rightPanel.add(recordsPanel);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // Add Log Out button at the bottom, separate from CRUD controls
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.setBackground(COLOR_BACKGROUND);
        JButton btnLogOut = new JButton("Log Out");
        styleButton(btnLogOut, COLOR_DANGER, COLOR_DANGER_HOVER);
        btnLogOut.addActionListener(e -> logOut());
        southPanel.add(btnLogOut);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadTable();

        // Event Listeners
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clear());
        btnAddRecord.addActionListener(e -> addStudentRecord());
        btnUpdateRecord.addActionListener(e -> updateStudentRecord());
        btnDeleteRecord.addActionListener(e -> deleteStudentRecord());

        table.getSelectionModel().addListSelectionListener(e -> {
            // Prevent the event from firing multiple times
            if (e.getValueIsAdjusting()) {
                return;
            }
            populateFormFromTable();
        });

        recordsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            populateRecordFormFromTable();
        });
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int y, String labelText, JTextField textField) {
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0;
        panel.add(new JLabel(labelText), gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.weightx = 1;
        styleTextField(textField);
        panel.add(textField, gbc);
    }

    private void addStudent() {
            String idText = txtId.getText();
            String name = txtName.getText();
            String program = txtProgram.getText();
            String yearText = txtYear.getText();
            String section = txtSection.getText();
            String semester = txtSemester.getText();

            // Validate that all required fields are filled
            if (idText.trim().isEmpty() || name.trim().isEmpty() || program.trim().isEmpty() || yearText.trim().isEmpty() || semester.trim().isEmpty()
                || section.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled out to add a new student.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                boolean success = dao.addStudent(new Student(
                        idText,
                        name,
                        program,
                        Integer.parseInt(yearText),
                        section,
                        semester
                ));
                if (success) {
                    clear();
                    loadTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Could not add student. The ID '" + idText + "' may already exist.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for the Year.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
    }

    private void updateStudent() {
            String idText = txtId.getText();
            String name = txtName.getText();
            String program = txtProgram.getText();
            String yearText = txtYear.getText();
            String section = txtSection.getText();
            String semester = txtSemester.getText();

            if (idText.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a student from the table to update.", "Update Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Validate that all required fields are filled
            if (name.trim().isEmpty() || program.trim().isEmpty() || yearText.trim().isEmpty() || semester.trim().isEmpty()
                || section.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All student detail fields must be filled out to perform an update.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                dao.updateStudent(new Student(
                        idText,
                        name,
                        program,
                        Integer.parseInt(yearText),
                        section,
                        semester
                ));
                clear();
                loadTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for the Year.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
    }

    private void deleteStudent() {
            String idText = txtId.getText();
            if (idText.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a student from the table to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dao.deleteStudent(idText);
            clear();
            loadTable();
    }

    private void addStudentRecord() {
        String studentId = txtId.getText();
        if (studentId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String courseName = txtCourseName.getText();
        String grade = txtGrade.getText();
        if (courseName.trim().isEmpty() || grade.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Name and Grade cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StudentRecord record = new StudentRecord(studentId, courseName, grade, loggedInUser.getUsername());
        if (recordDAO.addRecord(record)) {
            txtCourseName.setText("");
            txtGrade.setText("");
            loadRecordTableForStudent(studentId); // Refresh the records table
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add record.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudentRecord() {
        int selectedRecordRow = recordsTable.getSelectedRow();
        if (selectedRecordRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record from the course table to update.", "Update Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = txtId.getText();
        String courseName = txtCourseName.getText();
        String grade = txtGrade.getText();

        if (courseName.trim().isEmpty() || grade.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Name and Grade cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // We need the original record's ID to update it in the database.
        // A robust way is to fetch the records again and get the one at the selected index.
        java.util.List<StudentRecord> records = recordDAO.getRecordsForStudent(studentId);
        if (records.size() > selectedRecordRow) {
            int recordId = records.get(selectedRecordRow).getId();
            StudentRecord updatedRecord = new StudentRecord(recordId, studentId, courseName, grade, loggedInUser.getUsername());

            if (recordDAO.updateRecord(updatedRecord)) {
                txtCourseName.setText("");
                txtGrade.setText("");
                loadRecordTableForStudent(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update record.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteStudentRecord() {
        int selectedRecordRow = recordsTable.getSelectedRow();
        if (selectedRecordRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record from the course table to delete.", "Delete Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this record?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String studentId = txtId.getText();
        java.util.List<StudentRecord> records = recordDAO.getRecordsForStudent(studentId);
        if (records.size() > selectedRecordRow) {
            int recordId = records.get(selectedRecordRow).getId();
            if (recordDAO.deleteRecord(recordId)) {
                txtCourseName.setText("");
                txtGrade.setText("");
                loadRecordTableForStudent(studentId);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete record.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateFormFromTable() {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(getStringValue(model, row, 0));
                txtName.setText(getStringValue(model, row, 1));
                txtProgram.setText(getStringValue(model, row, 2));
                txtYear.setText(getStringValue(model, row, 3));
                txtSection.setText(getStringValue(model, row, 4));
                txtSemester.setText(getStringValue(model, row, 5));
                txtId.setEditable(false); // Prevent editing ID of existing record
                styleTextField(txtId);
                loadRecordTableForStudent(txtId.getText());
            }
    }

    private void populateRecordFormFromTable() {
        int row = recordsTable.getSelectedRow();
        if (row >= 0) {
            txtCourseName.setText(getStringValue(recordsModel, row, 0));
            txtGrade.setText(getStringValue(recordsModel, row, 1));
        }
    }

    private String getStringValue(DefaultTableModel model, int row, int col) {
        Object value = model.getValueAt(row, col);
        return value == null ? "" : value.toString();
    }

    private void logOut() {
        dispose(); // Close the current MainGUI window
        SwingUtilities.invokeLater(LoginGUI::new); // Open a new LoginGUI on the EDT
    }

    // Helper method to style buttons for a modern look
    private void styleButton(JButton button, Color background, Color hover) {
        button.setFont(FONT_MAIN);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(hover);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(background);
            }
        });
    }

    // Helper method to style text fields
    private void styleTextField(JTextField field) {
        field.setFont(FONT_MAIN);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER);
        Border padding = BorderFactory.createEmptyBorder(5, 5, 5, 5);
        field.setBorder(BorderFactory.createCompoundBorder(line, padding));
        if (!field.isEditable()) {
            field.setBackground(new Color(233, 236, 239)); // A slightly different background for read-only fields
        } else {
            // Ensure editable fields have a standard white background
            field.setBackground(Color.WHITE);
        }
    }

    // Helper method to style the JTable
    private void styleTable(JTable table) {
        table.setFont(FONT_MAIN);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(COLOR_TEXT_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(COLOR_PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(COLOR_BORDER);
    }

    private void loadTable() {
        model.setRowCount(0);
        for (Student s : dao.getAllStudents()) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getProgram(),
                    s.getYear(),
                    s.getSection(),
                    s.getSemester(),
                    });
        }
    }

    private void loadRecordTableForStudent(String studentId) {
        recordsModel.setRowCount(0);
        java.util.List<StudentRecord> records = recordDAO.getRecordsForStudent(studentId);
        for (StudentRecord record : records) {
            recordsModel.addRow(new Object[]{record.getCourseName(), record.getGrade(), record.getAdminId()});
        }
    }

    private void clear() {
        txtId.setText("");
        txtName.setText("");
        txtProgram.setText("");
        txtYear.setText("");
        txtSection.setText("");
        txtSemester.setText("");
        txtId.setEditable(true); // Make ID field editable for new entries
        styleTextField(txtId);
        table.clearSelection(); // Deselect any row in the table
        recordsModel.setRowCount(0); // Clear the records table
        txtCourseName.setText("");
        txtGrade.setText("");
    }

    public static void main(String[] args) {
        // Ensure the GUI is created and updated on the Event Dispatch Thread
        SwingUtilities.invokeLater(LoginGUI::new);
    }

    private void updateStudentInfo() {
        String name = txtStudentName.getText();
        String program = txtStudentProgram.getText();
        String yearText = txtStudentYear.getText();
        String section = txtStudentSection.getText();
        String semester = txtStudentSemester.getText();

        if (name.trim().isEmpty() || program.trim().isEmpty() || yearText.trim().isEmpty() || section.trim().isEmpty() || semester.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled out.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int year = Integer.parseInt(yearText);
            Student updatedStudent = new Student(
                loggedInUser.getUsername(),
                name,
                program,
                year,
                section,
                semester
            );
            dao.updateStudent(updatedStudent);
            JOptionPane.showMessageDialog(this, "Your information has been updated successfully.", "Update Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Year Level.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
