public class Teacher {

    private String id; // TR-CODE
    private String name;
    private String program;

    public Teacher(String id, String name, String program) {
        this.id = id;
        this.name = name;
        this.program = program;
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
}