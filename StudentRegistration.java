import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StudentRegistration {

    static final int MIN_AGE = 1;
    static final int MAX_AGE = 120;
    static final double MIN_GRADE = 0.0;
    static final double MAX_GRADE = 100.0;
    static final int MAX_NAME_LENGTH = 50;

    private static final List<Student> students = new ArrayList<>();

    /** Represents one registered student. */
    static class Student {
        private final String name;
        private final int age;
        private final double grade;

        Student(String name, int age, double grade) {
            this.name = name;
            this.age = age;
            this.grade = grade;
        }

        String getName() {
            return name;
        }

        int getAge() {
            return age;
        }

        double getGrade() {
            return grade;
        }

        @Override
        public String toString() {
            return "Name: " + name + ", Age: " + age + ", Grade: " + grade;
        }
    }

    public static void addStudent(String name, int age, double grade) {
        validateName(name);
        validateAge(age);
        validateGrade(grade);

        String cleanName = name.trim();
        if (isDuplicate(cleanName, age)) {
            throw new IllegalArgumentException("Student already registered: " + cleanName);
        }

        Student student = new Student(cleanName, age, grade);
        students.add(student);

        System.out.println("Student Added!");
        System.out.println(student);
    }

    public static void displayStudents() {
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        for (Student student : students) {
            System.out.println(student);
        }
    }

    static List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    static int getStudentCount() {
        return students.size();
    }

    static void clearStudents() {
        students.clear();
    }

    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name must not exceed " + MAX_NAME_LENGTH + " characters.");
        }
        if (!name.trim().matches("[\\p{L} .'-]+")) {
            throw new IllegalArgumentException("Name contains invalid characters.");
        }
    }

    private static void validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }
    }

    private static void validateGrade(double grade) {
        if (Double.isNaN(grade) || grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new IllegalArgumentException("Grade must be between " + MIN_GRADE + " and " + MAX_GRADE + ".");
        }
    }

    private static boolean isDuplicate(String name, int age) {
        for (Student student : students) {
            if (student.name.equalsIgnoreCase(name) && student.age == age) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        String[][] testData = {
            {"", "-5", "150"},
            {"John", "20", "85"},
            {"John", "20", "85"}
        };

        for (String[] row : testData) {
            try {
                addStudent(row[0], Integer.parseInt(row[1]), Double.parseDouble(row[2]));
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("\nRegistered students:");
        displayStudents();
    }
}
