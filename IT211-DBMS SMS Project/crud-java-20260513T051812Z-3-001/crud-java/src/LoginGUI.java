// ===============================
// LoginGUI.java (DATABASE LOGIN)
// ===============================

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;

class LoginGUI extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private UserDAO dao = new UserDAO();

    // Define a professional color palette and fonts for a consistent look and feel
    private static final Color COLOR_BACKGROUND = new Color(240, 242, 245);
    private static final Color COLOR_PRIMARY = new Color(0, 123, 255);
    private static final Color COLOR_PRIMARY_HOVER = new Color(0, 105, 217);
    private static final Color COLOR_TEXT_DARK = new Color(33, 37, 41);
    private static final Color COLOR_BORDER = new Color(206, 212, 218);
    private static final Font FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);

    public LoginGUI() {
        setTitle("Secure Login System");
        setSize(400, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BACKGROUND);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(COLOR_BACKGROUND);
        card.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = new JLabel("LOGIN", JLabel.CENTER);
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT_DARK);
        card.add(title, BorderLayout.NORTH);

        // Use GridBagLayout for a more flexible and professional-looking form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0; // Do not stretch label column
        JLabel userLabel = new JLabel("SR-CODE / TR-CODE:");
        userLabel.setFont(FONT_MAIN);
        formPanel.add(userLabel, gbc);

        // Username TextField
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1; // Stretch input column
        txtUser = new JTextField();
        styleTextField(txtUser);
        formPanel.add(txtUser, gbc);

        // Password Label
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(FONT_MAIN);
        formPanel.add(passLabel, gbc);

        // Password Field
        gbc.gridx = 1;
        gbc.gridy = 1;
        txtPass = new JPasswordField();
        styleTextField(txtPass);
        formPanel.add(txtPass, gbc);

        // Show Password Checkbox
        JCheckBox chkShow = new JCheckBox("Show Password");
        chkShow.setBackground(COLOR_BACKGROUND);
        chkShow.setFont(FONT_MAIN);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_START; // Align checkbox to the left of its cell
        formPanel.add(chkShow, gbc);

        card.add(formPanel, BorderLayout.CENTER);

        JPanel btns = new JPanel(new BorderLayout(10, 5));
        btns.setBackground(COLOR_BACKGROUND);
        btns.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JButton btnLogin = new JButton(" Login");
        styleButton(btnLogin);
        btns.add(btnLogin, BorderLayout.CENTER);

        // Panel for registration buttons
        JPanel registerPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        registerPanel.setBackground(COLOR_BACKGROUND);
        JButton btnRegisterStudent = new JButton("Register as Student");
        JButton btnRegisterTeacher = new JButton("Register as Teacher");
        styleButton(btnRegisterStudent, new Color(108, 117, 125), new Color(85, 92, 98)); // Gray buttons
        styleButton(btnRegisterTeacher, new Color(108, 117, 125), new Color(85, 92, 98));
        registerPanel.add(btnRegisterStudent);
        registerPanel.add(btnRegisterTeacher);
        btns.add(registerPanel, BorderLayout.SOUTH);
        card.add(btns, BorderLayout.SOUTH);

        // Event Listeners
        chkShow.addActionListener(e -> {
            if (chkShow.isSelected()) {
                txtPass.setEchoChar((char) 0); // Show password
            } else {
                txtPass.setEchoChar('●'); // Hide password
            }
        });
        btnLogin.addActionListener(e -> login());
        btnRegisterStudent.addActionListener(e -> new RegisterGUI());
        btnRegisterTeacher.addActionListener(e -> new AdminRegisterGUI());

        add(card);
        setVisible(true);
    }

    private void login() {
        String username = txtUser.getText();
        String password = String.valueOf(txtPass.getPassword());

        if (username.trim().isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User u = dao.login(username, password);
        if (u != null) {
            JOptionPane.showMessageDialog(this, "Welcome " + u.getUsername() + " (" + u.getRole() + ")");
            dispose();
            // Pass the user object to MainGUI to enable role-based features
            new MainGUI(u);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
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

    // Overloaded helper method to style buttons with custom colors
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
    }
}
