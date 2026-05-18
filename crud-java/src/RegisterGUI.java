import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;

public class RegisterGUI extends JFrame {

    private JTextField txtSrCode;
    private JTextField txtName;
    private JTextField txtYear;
    private JTextField txtSection;
    private JPasswordField txtPass;
    private UserDAO userDAO = new UserDAO();
    private StudentDAO studentDAO = new StudentDAO();

    // Define a professional color palette and fonts for a consistent look and feel
    private static final Color COLOR_BACKGROUND = new Color(240, 242, 245);
    private static final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private static final Color COLOR_PRIMARY_HOVER = new Color(0, 105, 217);
    private static final Color COLOR_TEXT_DARK = new Color(33, 37, 41);
    private static final Color COLOR_BORDER = new Color(206, 212, 218);
    private static final Font FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);

    public RegisterGUI() {
        setTitle("Register User");
        setSize(400, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(COLOR_BACKGROUND);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BACKGROUND);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(FONT_MAIN);
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        txtName = new JTextField();
        styleTextField(txtName);
        formPanel.add(txtName, gbc);

        // SR-CODE (Username)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel userLabel = new JLabel("SR-CODE (xx-xxxxx):");
        userLabel.setFont(FONT_MAIN);
        formPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        txtSrCode = new JTextField();
        styleTextField(txtSrCode);
        formPanel.add(txtSrCode, gbc);

        // Year Level
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel yearLabel = new JLabel("Year Level:");
        yearLabel.setFont(FONT_MAIN);
        formPanel.add(yearLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        txtYear = new JTextField();
        styleTextField(txtYear);
        formPanel.add(txtYear, gbc);

        // Section
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel sectionLabel = new JLabel("Section:");
        sectionLabel.setFont(FONT_MAIN);
        formPanel.add(sectionLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        txtSection = new JTextField();
        styleTextField(txtSection);
        formPanel.add(txtSection, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(FONT_MAIN);
        formPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1;
        txtPass = new JPasswordField();
        styleTextField(txtPass);
        formPanel.add(txtPass, gbc);

        // Show Password Checkbox
        JCheckBox chkShow = new JCheckBox("Show Password");
        chkShow.setBackground(COLOR_BACKGROUND);
        chkShow.setFont(FONT_MAIN);
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.LINE_START;
        formPanel.add(chkShow, gbc);

        // Register Button
        JButton btnRegister = new JButton("Register");
        styleButton(btnRegister);
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.LINE_END;
        formPanel.add(btnRegister, gbc);

        btnRegister.addActionListener(e -> register());

        // Event listener for the checkbox
        chkShow.addActionListener(e -> {
            if (chkShow.isSelected()) {
                txtPass.setEchoChar((char) 0); // Show password
            } else {
                txtPass.setEchoChar('●'); // Hide password
            }
        });

        add(formPanel);
        setVisible(true);
    }

    private void register() {
        String name = txtName.getText();
        String srCode = txtSrCode.getText();
        String yearText = txtYear.getText();
        String section = txtSection.getText();
        String password = String.valueOf(txtPass.getPassword());

        if (name.trim().isEmpty() || srCode.trim().isEmpty() || yearText.trim().isEmpty() || section.trim().isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // First, try to register the user account
        boolean userCreated = userDAO.register(new User(srCode, PasswordUtil.hash(password), "USER"));

        if (!userCreated) {
            JOptionPane.showMessageDialog(
                this,
                "Could not create user account. The SR-CODE may already be registered.",
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            int year = Integer.parseInt(yearText);
            // If user account is created, create the corresponding student record
            // The other fields (program, semester) will be blank for an admin to fill in later.
            studentDAO.addStudent(new Student(srCode, name, "", year, section, ""));
        } catch (NumberFormatException e) {
            userDAO.deleteUser(srCode); // Rollback: delete the user if student creation fails
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Year Level.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return; // Stop execution
        }

        JOptionPane.showMessageDialog(this, "Registration Successful! You can now log in.");
        dispose();
    }

    // Helper method to style buttons for a modern look
    private void styleButton(JButton button) {
        button.setFont(FONT_MAIN);
        button.setBackground(COLOR_PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect for interactivity
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(COLOR_PRIMARY);
            }
        });
    }

    // Helper method to style text fields
    private void styleTextField(JTextField field) {
        field.setFont(FONT_MAIN);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER);
        Border padding = BorderFactory.createEmptyBorder(5, 5, 5, 5);
        field.setBorder(BorderFactory.createCompoundBorder(line, padding));
    }

    // Helper method to style combo boxes
    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_MAIN);
        comboBox.setBackground(Color.WHITE);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER);
        Border padding = BorderFactory.createEmptyBorder(5, 5, 5, 5);
        comboBox.setBorder(BorderFactory.createCompoundBorder(line, padding));
    }
}