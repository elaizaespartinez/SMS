import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;

public class AdminRegisterGUI extends JFrame {

    private JTextField txtTrCode;
    private JTextField txtName;
    private JTextField txtProgram;
    private JPasswordField txtPass;
    private UserDAO userDAO = new UserDAO();
    private TeacherDAO teacherDAO = new TeacherDAO();

    // Define a professional color palette and fonts for a consistent look and feel
    private static final Color COLOR_BACKGROUND = new Color(240, 242, 245);
    private static final Color COLOR_PRIMARY = new Color(40, 167, 69); // Green for admin/teacher
    private static final Color COLOR_PRIMARY_HOVER = new Color(33, 136, 56);
    private static final Color COLOR_BORDER = new Color(206, 212, 218);
    private static final Font FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);

    public AdminRegisterGUI() {
        setTitle("Teacher/Admin Registration");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(COLOR_BACKGROUND);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BACKGROUND);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Full Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        txtName = new JTextField();
        styleTextField(txtName);
        formPanel.add(txtName, gbc);

        // Program Teaching
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Program Teaching:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        txtProgram = new JTextField();
        styleTextField(txtProgram);
        formPanel.add(txtProgram, gbc);

        // TR-CODE (Username)
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("TR-CODE (xx-xxxxx):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        txtTrCode = new JTextField();
        styleTextField(txtTrCode);
        formPanel.add(txtTrCode, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        txtPass = new JPasswordField();
        styleTextField(txtPass);
        formPanel.add(txtPass, gbc);

        // Show Password Checkbox
        JCheckBox chkShow = new JCheckBox("Show Password");
        chkShow.setBackground(COLOR_BACKGROUND);
        chkShow.setFont(FONT_MAIN);
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.LINE_START;
        formPanel.add(chkShow, gbc);

        // Register Button
        JButton btnRegister = new JButton("Register as Teacher");
        styleButton(btnRegister);
        gbc.gridx = 1; gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.LINE_END;
        formPanel.add(btnRegister, gbc);

        btnRegister.addActionListener(e -> register());

        chkShow.addActionListener(e -> {
            if (chkShow.isSelected()) {
                txtPass.setEchoChar((char) 0);
            } else {
                txtPass.setEchoChar('●');
            }
        });

        add(formPanel);
        setVisible(true);
    }

    private void register() {
        String name = txtName.getText();
        String program = txtProgram.getText();
        String trCode = txtTrCode.getText();
        String password = String.valueOf(txtPass.getPassword());

        if (name.trim().isEmpty() || program.trim().isEmpty() || trCode.trim().isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean userCreated = userDAO.register(new User(trCode, PasswordUtil.hash(password), "ADMIN"));

        if (!userCreated) {
            JOptionPane.showMessageDialog(this, "Could not create user account. The TR-CODE may already be registered.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean teacherCreated = teacherDAO.addTeacher(new Teacher(trCode, name, program));
        if (!teacherCreated) {
            userDAO.deleteUser(trCode); // Rollback: delete the user if teacher creation fails
            JOptionPane.showMessageDialog(this, "Could not create teacher record.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Teacher/Admin Registration Successful! You can now log in.");
        dispose();
    }

    private void styleButton(JButton button) {
        button.setFont(FONT_MAIN);
        button.setBackground(COLOR_PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(COLOR_PRIMARY);
            }
        });
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_MAIN);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER);
        Border padding = BorderFactory.createEmptyBorder(5, 5, 5, 5);
        field.setBorder(BorderFactory.createCompoundBorder(line, padding));
    }
}