package org.studentmanagement;

import java.util.ArrayList;

public class Student {
    private String name;
    private ArrayList<Double> marks;
    private double aggregate;
    private char grade;

    public Student(String name) {
        this.name = name;
        this.marks = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void addMarks(double mark) {
        if (mark <0 || mark>100) throw new IllegalArgumentException("Wrong input");
        marks.add(mark);
        calculateAggregateAndGrade();
    }

    private void calculateAggregateAndGrade() {
        if (marks.isEmpty()) return;

        double total = 0;
        for (double m : marks) {
            total += m;
        }

        aggregate = total / marks.size();

        if (aggregate >= 90) grade = 'A';
        else if (aggregate >= 75) grade = 'B';
        else if (aggregate >= 60) grade = 'C';
        else grade = 'D';
    }


    public String toFileString() {
        return "Name: " + name +
                " | Marks: " + marks +
                " | Aggregate: " + String.format("%.2f", aggregate) +
                " | Grade: " + grade;
    }




    @Override
    public String toString() {
        return "Name: " + name +
                " | Marks: " + marks +
                " | Aggregate: " + String.format("%.2f", aggregate) +
                " | Grade: " + grade;
    }
}
