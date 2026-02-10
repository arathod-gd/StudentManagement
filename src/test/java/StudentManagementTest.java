import org.junit.jupiter.api.*;
import org.studentmanagement.FileService;
import org.studentmanagement.Student;

import java.io.File;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class StudentManagementTest {

    private static final String DATASET_PATH = "src/main/resources/Dataset.txt";

    @BeforeEach
    void cleanDataset() {
        // Delete the dataset file before each test to have a clean state
        File file = new File(DATASET_PATH);
        if (file.exists()) {
            file.delete();
        }
    }

    @Test
    void testStudentCreationAndMarks() {
        Student student = new Student("John Doe");
        student.addMarks(85);
        student.addMarks(95);

        assertEquals("John Doe", student.getName());
        String fileString = student.toFileString();
        assertTrue(fileString.contains("John Doe"));
        assertTrue(fileString.contains("[85.0, 95.0]"));
        assertTrue(fileString.contains("Aggregate: 90.00"));
        assertTrue(fileString.contains("Grade: A"));
    }

    @Test
    void testSaveAndLoadStudents() {
        Student s1 = new Student("Alice");
        s1.addMarks(75);
        Student s2 = new Student("Bob");
        s2.addMarks(65);

        ArrayList<Student> students = new ArrayList<>();
        students.add(s1);
        students.add(s2);

        FileService.saveStudents(students);

        ArrayList<String> lines = FileService.loadStudentsFromFile();

        assertEquals(2, lines.size());
        assertTrue(lines.get(0).contains("Alice"));
        assertTrue(lines.get(1).contains("Bob"));
    }

    @Test
    void testUpdateStudentMarks() {
        Student student = new Student("Charlie");
        student.addMarks(70);
        ArrayList<Student> students = new ArrayList<>();
        students.add(student);
        FileService.saveStudents(students);

        // Add new marks for Charlie
        ArrayList<Double> newMarks = new ArrayList<>();
        newMarks.add(80.0);
        FileService.updateStudentMarks("Charlie", newMarks);

        ArrayList<String> lines = FileService.loadStudentsFromFile();
        String charlieLine = lines.stream()
                .filter(line -> line.startsWith("Name: Charlie "))
                .findFirst()
                .orElse(null);

        assertNotNull(charlieLine);
        assertTrue(charlieLine.contains("70.0"));
        assertTrue(charlieLine.contains("80.0"));
        assertTrue(charlieLine.contains("Aggregate: 75.00"));  // (70 + 80)/2 = 75
        assertTrue(charlieLine.contains("Grade: B"));
    }

    @Test
    void testIsStudentInFile() {
        Student student = new Student("Diana");
        student.addMarks(90);
        ArrayList<Student> students = new ArrayList<>();
        students.add(student);
        FileService.saveStudents(students);

        assertTrue(FileService.isStudentInFile("Diana"));
        assertFalse(FileService.isStudentInFile("Unknown"));
    }
}
