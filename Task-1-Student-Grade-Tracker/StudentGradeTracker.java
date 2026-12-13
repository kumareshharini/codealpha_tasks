import java.util.ArrayList;
import java.util.Scanner;

class Student {
    String name;
    int marks;

    Student(String name, int marks) {
        this.name = name;
        this.marks = marks;
    }
}

public class StudentGradeTracker {

    static ArrayList<Student> students = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    // Add student
    static void addStudent() {

        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        System.out.print("Enter marks (0-100): ");
        int marks = sc.nextInt();
        sc.nextLine();

        if (marks < 0 || marks > 100) {
            System.out.println("Invalid marks!");
            return;
        }

        students.add(new Student(name, marks));

        System.out.println("Student added successfully!");
    }

    // Display students
    static void displayStudents() {

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.println("\n--- Student Details ---");

        for (Student s : students) {
            System.out.println("Name: " + s.name +
                               " | Marks: " + s.marks);
        }
    }

    // Calculate average
    static void calculateAverage() {

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int total = 0;

        for (Student s : students) {
            total += s.marks;
        }

        double average = (double) total / students.size();

        System.out.println("Average Marks: " + average);
    }

    // Find highest marks
    static void findHighest() {

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int highest = students.get(0).marks;

        for (Student s : students) {
            if (s.marks > highest) {
                highest = s.marks;
            }
        }

        System.out.println("Highest Marks: " + highest);
    }

    // Find lowest marks
    static void findLowest() {

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int lowest = students.get(0).marks;

        for (Student s : students) {
            if (s.marks < lowest) {
                lowest = s.marks;
            }
        }

        System.out.println("Lowest Marks: " + lowest);
    }

    // Main method
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== STUDENT GRADE TRACKER =====");
            System.out.println("1. Add Student");
            System.out.println("2. Display Students");
            System.out.println("3. Calculate Average");
            System.out.println("4. Find Highest Marks");
            System.out.println("5. Find Lowest Marks");
            System.out.println("6. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    displayStudents();
                    break;

                case 3:
                    calculateAverage();
                    break;

                case 4:
                    findHighest();
                    break;

                case 5:
                    findLowest();
                    break;

                case 6:
                    System.out.println("Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);

        sc.close();
    }
}