import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentRecordDAO {

    public StudentRecordDAO() {
        createTable();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS student_records ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "student_id TEXT NOT NULL,"
                + "course_name TEXT NOT NULL,"
                + "grade TEXT NOT NULL,"
                + "admin_id TEXT NOT NULL,"
                + "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE"
                + ")";
        try (Connection con = DBConnection.connect(); Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addRecord(StudentRecord record) {
        String sql = "INSERT INTO student_records(student_id, course_name, grade, admin_id) VALUES(?,?,?,?)";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, record.getStudentId());
            ps.setString(2, record.getCourseName());
            ps.setString(3, record.getGrade());
            ps.setString(4, record.getAdminId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<StudentRecord> getRecordsForStudent(String studentId) {
        List<StudentRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM student_records WHERE student_id = ?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(new StudentRecord(
                        rs.getInt("id"),
                        rs.getString("student_id"),
                        rs.getString("course_name"),
                        rs.getString("grade"),
                        rs.getString("admin_id")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return records;
    }

    public boolean updateRecord(StudentRecord record) {
        String sql = "UPDATE student_records SET course_name = ?, grade = ?, admin_id = ? WHERE id = ?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, record.getCourseName());
            ps.setString(2, record.getGrade());
            ps.setString(3, record.getAdminId());
            ps.setInt(4, record.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteRecord(int recordId) {
        String sql = "DELETE FROM student_records WHERE id = ?";
        try (Connection con = DBConnection.connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}