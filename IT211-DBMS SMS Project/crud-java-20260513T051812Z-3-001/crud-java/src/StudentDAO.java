// ===============================
// StudentDAO.java (DATABASE LOGIC)
// ===============================

import java.sql.*;
import java.util.ArrayList;

public class StudentDAO {

    public StudentDAO() {
        createTable();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS students ("
                + "id TEXT PRIMARY KEY,"
                + "name TEXT,"
                + "program TEXT,"
                + "year INTEGER,"
                + "section TEXT,"
                + "semester TEXT)";
        try (Connection con = DBConnection.connect(); Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

// CREATE
    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students(id, name, program, year, section, semester) VALUES(?,?,?,?,?,?)";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getProgram());
            ps.setInt(4, s.getYear());
            ps.setString(5, s.getSection());
            ps.setString(6, s.getSemester());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            // Specifically check for the unique constraint violation for the primary key
            if (e.getErrorCode() == 19 && e.getMessage().contains("UNIQUE constraint failed: students.id")) {
                System.err.println("Add student failed: ID '" + s.getId() + "' already exists.");
            } else {
                e.printStackTrace();
            }
            return false;
        }
    }

// READ
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> list = new ArrayList<>();
        StudentRecordDAO recordDAO = new StudentRecordDAO();
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.connect(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Student student = new Student(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("program"),
                        rs.getInt("year"),
                        rs.getString("section"),
                        rs.getString("semester")
                );
                student.setRecords(recordDAO.getRecordsForStudent(student.getId()));
                list.add(student);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Student getStudentById(String studentId) {
        String sql = "SELECT * FROM students WHERE id = ?";
        Student student = null;
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                student = new Student(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("program"),
                        rs.getInt("year"),
                        rs.getString("section"),
                        rs.getString("semester")
                );
                StudentRecordDAO recordDAO = new StudentRecordDAO();
                student.setRecords(recordDAO.getRecordsForStudent(studentId));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return student;
    }

// UPDATE
    public void updateStudent(Student s) {
        String sql = "UPDATE students SET name=?, program=?, year=?, section=?, semester=? WHERE id=?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getProgram());
            ps.setInt(3, s.getYear());
            ps.setString(4, s.getSection());
            ps.setString(5, s.getSemester());
            ps.setString(6, s.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

// DELETE
    public void deleteStudent(String id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
