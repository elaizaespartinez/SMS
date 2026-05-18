// ===============================
// Student.java (MODEL)
// ===============================

import java.util.List;
import java.util.ArrayList;

public class Student {

    private String id;
    private String name;
    private String program;
    private int year;
    private String section;
    private String semester;
    private List<StudentRecord> records;

    public Student(String id, String name, String program, int year, String section, String semester) {
        this.id = id;
        this.name = name;
        this.program = program;
        this.year = year;
        this.section = section;
        this.semester = semester;
        this.records = new ArrayList<>(); // Always initialize the list
    }

    public Student(String name, int year) {
        this(null, name, "", year, "", "");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getProgram() {
        return program;
    }

    public int getYear() {
        return year;
    }

    public String getSection() {
        return section;
    }

    public String getSemester() {
        return semester;
    }

    public List<StudentRecord> getRecords() { return records; }

    public void setRecords(List<StudentRecord> records) { this.records = records; }
}
