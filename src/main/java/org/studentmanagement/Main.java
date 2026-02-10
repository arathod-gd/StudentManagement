package org.studentmanagement;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        System.out.println("============= Student Management System =============");

        while (true) {
            showMenu();
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {

                case 1:
                    System.out.print("Enter student name: ");
                    String name = sc.nextLine();
                    students.add(new Student(name));
                    System.out.println("Student created successfully!");
                    break;

                case 2:
                    System.out.print("Enter student name to add marks: ");
                    String nameForMarks = sc.nextLine();

                    System.out.print("Enter total number of subjects: ");
                    int subjects = sc.nextInt();
                    ArrayList<Double> newMarks = new ArrayList<>();

                    for (int i = 1; i <= subjects; i++) {
                        System.out.print("Enter marks for subject " + i + ": ");
                        double mark = sc.nextDouble();
                        newMarks.add(mark);
                    }
                    sc.nextLine(); // consume leftover newline

                    FileService.updateStudentMarks(nameForMarks, newMarks);
                    break;




                case 3:
                    System.out.print("Enter student name to remove: ");
                    String removeName = sc.nextLine();

                    // Remove from in-memory list
                    Student s2 = findStudent(students, removeName);
                    if (s2 != null) {
                        students.remove(s2);
                        System.out.println("Student removed from in-memory list successfully!");
                    }

                    // Remove from file
                    ArrayList<String> lines = FileService.loadStudentsFromFile();
                    boolean foundInFile = false;
                    ArrayList<String> updatedLines = new ArrayList<>();

                    for (String line : lines) {
                        if (!line.startsWith("Name: " + removeName + " ")) {
                            updatedLines.add(line); // keep other students
                        } else {
                            foundInFile = true; // mark that we found the student
                        }
                    }

                    if (foundInFile) {
                        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/resources/Dataset.txt"))) {
                            for (String l : updatedLines) {
                                writer.write(l);
                                writer.newLine();
                            }
                        } catch (Exception e) {
                            System.out.println("Error updating file: " + e.getMessage());
                        }
                        System.out.println("Student removed from dataset file successfully!");
                    }

                    if (s2 == null && !foundInFile) {
                        System.out.println("Student not found!");
                    }
                    break;


                case 4:
                    System.out.print("Enter student name to search: ");
                    String searchName = sc.nextLine();
                    Student s3 = findStudent(students, searchName);

                    if (s3 != null) {
                        System.out.println(s3);
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 5:
                    ArrayList<String> allStudents = FileService.loadStudentsFromFile();

                    if (allStudents.isEmpty()) {
                        System.out.println("No students available in the dataset.");
                    } else {
                        System.out.println("----- Student List from Dataset.txt -----");
                        for (String studentLine : allStudents) {
                            System.out.println(studentLine);
                        }
                    }
                    break;


                case 6:
                    if (students.isEmpty()) {
                        System.out.println("No students to save.");
                    } else {
                        FileService.saveStudents(students);
                        students.clear();
                        System.out.println("List saved");
                    }
                    break;


                case 7:
                    System.out.println("Come back again!!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    public static void showMenu() {
        System.out.println("------------------------------------------------");
        System.out.println("1. Create Student");
        System.out.println("2. Add Marks");
        System.out.println("3. Remove Student");
        System.out.println("4. Search Student");
        System.out.println("5. Display All Students");
        System.out.println("6. Save");
        System.out.println("7. Exit");
        System.out.println("------------------------------------------------");
    }

    private static Student findStudent(ArrayList<Student> students, String name) {
        // 1. Search in-memory list first
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }

        // 2. Search in file
        ArrayList<String> allStudents = FileService.loadStudentsFromFile();
        for (String line : allStudents) {
            if (line.startsWith("Name: " + name + " ")) {
                // Parse the line into a Student object
                Student s = new Student(name);

                // Extract marks
                int start = line.indexOf("[");
                int end = line.indexOf("]");
                if (start != -1 && end != -1) {
                    String marksStr = line.substring(start + 1, end);
                    if (!marksStr.isEmpty()) {
                        for (String m : marksStr.split(",")) {
                            s.addMarks(Double.parseDouble(m.trim()));
                        }
                    }
                }

                return s;
            }
        }

        // Not found
        return null;
    }

}
