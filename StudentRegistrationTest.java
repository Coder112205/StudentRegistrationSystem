import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit and regression tests for StudentRegistration (JUnit 5).
 */
class StudentRegistrationTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp() {
        StudentRegistration.clearStudents();
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static int countOccurrences(String text, String part) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(part, index)) != -1) {
            count++;
            index += part.length();
        }
        return count;
    }

    // ---------- Valid input ----------

    @Test
    void addStudent_validData_isStored() {
        StudentRegistration.addStudent("John", 20, 85);

        assertEquals(1, StudentRegistration.getStudentCount());
        StudentRegistration.Student s = StudentRegistration.getStudents().get(0);
        assertEquals("John", s.getName());
        assertEquals(20, s.getAge());
        assertEquals(85.0, s.getGrade());
    }

    @Test
    void addStudent_validData_printsConfirmationWithFullRecord() {
        StudentRegistration.addStudent("John", 20, 85);

        assertTrue(output().contains("Student Added!"));
        assertTrue(output().contains("Name: John, Age: 20, Grade: 85.0"));
    }

    @Test
    void addStudent_trimsName() {
        StudentRegistration.addStudent("  Maria  ", 19, 90);

        assertEquals("Maria", StudentRegistration.getStudents().get(0).getName());
    }

    @Test
    void addStudent_acceptsAccentedAndPunctuatedNames() {
        StudentRegistration.addStudent("José O'Brien-Reyes Jr.", 22, 88);

        assertEquals(1, StudentRegistration.getStudentCount());
    }

    // ---------- Name validation ----------

    @Test
    void addStudent_emptyName_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("", 20, 85));
    }

    @Test
    void addStudent_whitespaceName_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("   ", 20, 85));
    }

    @Test
    void addStudent_nullName_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent(null, 20, 85));
    }

    @Test
    void addStudent_nameTooLong_rejected() {
        String longName = "A".repeat(StudentRegistration.MAX_NAME_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent(longName, 20, 85));
    }

    @Test
    void addStudent_nameAtMaxLength_accepted() {
        String name = "A".repeat(StudentRegistration.MAX_NAME_LENGTH);
        StudentRegistration.addStudent(name, 20, 85);

        assertEquals(1, StudentRegistration.getStudentCount());
    }

    @Test
    void addStudent_nameWithDigitsOrSymbols_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John123", 20, 85));
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John<script>", 20, 85));
    }

    @Test
    void addStudent_nameWithNewlineInside_rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistration.addStudent("John\nStudent Added!", 20, 85));
    }

    // ---------- Age validation ----------

    @Test
    void addStudent_negativeAge_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", -5, 85));
    }

    @Test
    void addStudent_zeroAge_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", 0, 85));
    }

    @Test
    void addStudent_ageAboveMax_rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistration.addStudent("John", StudentRegistration.MAX_AGE + 1, 85));
    }

    @Test
    void addStudent_ageBoundaries_accepted() {
        StudentRegistration.addStudent("Min", StudentRegistration.MIN_AGE, 85);
        StudentRegistration.addStudent("Max", StudentRegistration.MAX_AGE, 85);

        assertEquals(2, StudentRegistration.getStudentCount());
    }

    // ---------- Grade validation ----------

    @Test
    void addStudent_gradeAbove100_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", 20, 150));
    }

    @Test
    void addStudent_negativeGrade_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", 20, -0.1));
    }

    @Test
    void addStudent_nanGrade_rejected() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", 20, Double.NaN));
    }

    @Test
    void addStudent_gradeBoundaries_accepted() {
        StudentRegistration.addStudent("Low", 20, 0);
        StudentRegistration.addStudent("High", 20, 100);

        assertEquals(2, StudentRegistration.getStudentCount());
    }

    // ---------- Duplicates ----------

    @Test
    void addStudent_duplicate_rejected() {
        StudentRegistration.addStudent("John", 20, 85);

        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("John", 20, 85));
        assertEquals(1, StudentRegistration.getStudentCount());
    }

    @Test
    void addStudent_duplicateIgnoresCaseAndSpaces_rejected() {
        StudentRegistration.addStudent("John", 20, 85);

        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("  jOHN ", 20, 70));
    }

    @Test
    void addStudent_sameNameDifferentAge_accepted() {
        StudentRegistration.addStudent("John", 20, 85);
        StudentRegistration.addStudent("John", 21, 85);

        assertEquals(2, StudentRegistration.getStudentCount());
    }

    // ---------- Failure behaviour ----------

    @Test
    void addStudent_invalidData_doesNotPrintSuccessOrStore() {
        assertThrows(IllegalArgumentException.class, () -> StudentRegistration.addStudent("", -5, 150));

        assertFalse(output().contains("Student Added!"));
        assertEquals(0, StudentRegistration.getStudentCount());
    }

    @Test
    void getStudents_isReadOnly() {
        StudentRegistration.addStudent("John", 20, 85);

        assertThrows(UnsupportedOperationException.class, () -> StudentRegistration.getStudents().clear());
    }

    // ---------- Display ----------

    @Test
    void displayStudents_empty_printsMessage() {
        StudentRegistration.displayStudents();

        assertTrue(output().contains("No students registered."));
    }

    @Test
    void displayStudents_showsAllFields() {
        StudentRegistration.addStudent("John", 20, 85);
        captured.reset();

        StudentRegistration.displayStudents();

        assertTrue(output().contains("Name: John, Age: 20, Grade: 85.0"));
    }

    // ---------- Regression: original main() scenario ----------

    @Test
    void main_originalScenario_oneValidStudentTwoErrors() {
        StudentRegistration.main(new String[0]);
        String out = output();

        assertEquals(1, countOccurrences(out, "Student Added!"));
        assertEquals(2, countOccurrences(out, "Error: "));
        assertEquals(1, StudentRegistration.getStudentCount());
        assertEquals("John", StudentRegistration.getStudents().get(0).getName());
    }
}
