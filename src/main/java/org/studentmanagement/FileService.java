package org.studentmanagement;

import java.io.*;
import java.util.ArrayList;

public class FileService {

    private static final String FILE_PATH = "src/main/resources/Dataset.txt";

    // Append new students (used for creating new students)
    public static void saveStudents(ArrayList<Student> students) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            for (Student student : students) {
                writer.write(student.toFileString());
                writer.newLine();
            }
            System.out.println("Data saved successfully (appended)!");
        } catch (IOException e) {
            System.out.println("File save error: " + e.getMessage());
        }
    }

    // Load all students from the file as list of strings
    public static ArrayList<String> loadStudentsFromFile() {
        ArrayList<String> studentList = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) return studentList;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                studentList.add(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading dataset: " + e.getMessage());
        }

        return studentList;
    }

    // Check if student exists in file
    public static boolean isStudentInFile(String name) {
        ArrayList<String> allStudents = loadStudentsFromFile();
        for (String s : allStudents) {
            if (s.startsWith("Name: " + name + " ")) {
                return true;
            }
        }
        return false;
    }

    // Update marks for an existing student or create new if not present
    public static void updateStudentMarks(String name, ArrayList<Double> newMarks) {
        ArrayList<String> lines = loadStudentsFromFile();
        ArrayList<String> updatedLines = new ArrayList<>();
        boolean found = false;

        for (String line : lines) {
            if (line.startsWith("Name: " + name + " ")) {
                // Replace old marks with new marks
                double total = 0;
                for (double m : newMarks) total += m;
                double aggregate = newMarks.isEmpty() ? 0 : total / newMarks.size();

                char grade;
                if (aggregate >= 90) grade = 'A';
                else if (aggregate >= 75) grade = 'B';
                else if (aggregate >= 60) grade = 'C';
                else grade = 'D';

                String updatedLine = String.format(
                        "Name: %s | Marks: %s | Aggregate: %.2f | Grade: %s",
                        name, newMarks, aggregate, grade
                );

                updatedLines.add(updatedLine);
                found = true; // Mark that student was found and updated
            } else {
                // Keep other students as-is
                updatedLines.add(line);
            }
        }

        // If student not found, add as new
        if (!found) {
            double total = 0;
            for (double m : newMarks) total += m;
            double aggregate = newMarks.isEmpty() ? 0 : total / newMarks.size();

            char grade;
            if (aggregate >= 90) grade = 'A';
            else if (aggregate >= 75) grade = 'B';
            else if (aggregate >= 60) grade = 'C';
            else grade = 'D';

            String newLine = String.format(
                    "Name: %s | Marks: %s | Aggregate: %.2f | Grade: %s",
                    name, newMarks, aggregate, grade
            );

            updatedLines.add(newLine);
        }

        // Overwrite the file with updated data
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (String l : updatedLines) {
                writer.write(l);
                writer.newLine();
            }
            System.out.println("Marks updated successfully in dataset!");
        } catch (IOException e) {
            System.out.println("Error updating file: " + e.getMessage());
        }
    }


}
