public class StudentRecord {
    private int id;
    private String studentId;
    private String courseName;
    private String grade;
    private String adminId;

    public StudentRecord(int id, String studentId, String courseName, String grade, String adminId) {
        this.id = id;
        this.studentId = studentId;
        this.courseName = courseName;
        this.grade = grade;
        this.adminId = adminId;
    }

    // Constructor without id for adding new records
    public StudentRecord(String studentId, String courseName, String grade, String adminId) {
        this.studentId = studentId;
        this.courseName = courseName;
        this.grade = grade;
        this.adminId = adminId;
    }

    public int getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getGrade() {
        return grade;
    }

    public String getAdminId() {
        return adminId;
    }
}