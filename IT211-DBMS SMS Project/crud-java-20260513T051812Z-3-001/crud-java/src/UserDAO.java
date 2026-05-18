// ===============================
// UserDAO.java (AUTH DATABASE)
// ===============================

import java.sql.*;

class UserDAO {

    public UserDAO() {
        createTable();
        createDefaultAdmin();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE,"
                + "password TEXT,"
                + "role TEXT)";
        try (Connection con = DBConnection.connect(); Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createDefaultAdmin() {
        if (login("admin", "admin123") == null) {
            register(new User("admin", PasswordUtil.hash("admin123"), "ADMIN"));
        }
    }

// REGISTER
    public boolean register(User u) {
        // The password in the User object should already be hashed
        String sql = "INSERT INTO users(username,password,role) VALUES(?,?,?)";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // Specifically check for the unique constraint violation
            if (e.getErrorCode() == 19 && e.getMessage().contains("UNIQUE constraint failed: users.username")) {
                System.err.println("Registration failed: Username '" + u.getUsername() + "' already exists.");
            } else {
                e.printStackTrace();
            }
            return false;
        }
    }

// LOGIN
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password");
                String enteredHash = PasswordUtil.hash(password);
                // Compare the hash of the entered password with the stored hash
                if (storedHash != null && storedHash.equals(enteredHash)) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

// DELETE
    public void deleteUser(String username) {
        String sql = "DELETE FROM users WHERE username=?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
