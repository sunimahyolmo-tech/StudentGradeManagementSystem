import java.io.*;
import java.util.*;

// ---------- Interface ----------
interface Printable {
    void print();  // For printing report cards
}

// ---------- Course Class ----------
class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String courseName;
    private double marks;

    public Course(String courseName, double marks) {
        this.courseName = courseName;
        this.marks = marks;
    }

    public String getCourseName() {
        return courseName;
    }

    public double getMarks() {
        return marks;
    }

    public String getGrade() {
        if (marks >= 90) return "A";
        else if (marks >= 80) return "B";
        else if (marks >= 70) return "C";
        else if (marks >= 60) return "D";
        else return "F";
    }
}

// ---------- Custom Exception ----------
class InvalidStudentIDException extends Exception {
    public InvalidStudentIDException(String message) {
        super(message);
    }
}

// ---------- Abstract Student Class ----------
abstract class Student implements Printable, Serializable {
    private static final long serialVersionUID = 1L;
    protected int id;
    protected String name;
    protected List<Course> courses;

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void addCourse(String courseName, double marks) {
        courses.add(new Course(courseName, marks));
    }

    public abstract void calculateGrade();

    @Override
    public void print() {
        System.out.println("\n----- Report Card -----");
        System.out.println("ID: " + id + " | Name: " + name);
        for (Course c : courses) {
            System.out.println(c.getCourseName() + " - " + c.getMarks() + " - " + c.getGrade());
        }
        System.out.println("-----------------------\n");
    }
}

// ---------- Undergraduate Student ----------
class UndergraduateStudent extends Student {
    private static final long serialVersionUID = 1L;
    private double scholarship;

    public UndergraduateStudent(int id, String name, double scholarship) {
        super(id, name);
        this.scholarship = scholarship;
    }

    @Override
    public void calculateGrade() {
        System.out.println("Grades for Undergraduate Student: " + name);
        for (Course c : courses) {
            System.out.println(c.getCourseName() + " -> " + c.getGrade());
        }
    }
}

// ---------- Postgraduate Student ----------
class PostgraduateStudent extends Student {
    private static final long serialVersionUID = 1L;
    private String researchTopic;

    public PostgraduateStudent(int id, String name, String researchTopic) {
        super(id, name);
        this.researchTopic = researchTopic;
    }

    @Override
    public void calculateGrade() {
        System.out.println("Grades for Postgraduate Student: " + name);
        for (Course c : courses) {
            System.out.println(c.getCourseName() + " -> " + c.getGrade());
        }
    }
}

// ---------- Main Class ----------
public class StudentGradeManagementSystem {
    private static List<Student> studentList = new ArrayList<>();
    private static final String FILE_NAME = "students.dat";

    public static void main(String[] args) {
        loadData();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n--- Student Grade Management System ---");
            System.out.println("1. Add Student");
            System.out.println("2. Add Course & Marks");
            System.out.println("3. Print Report Card");
            System.out.println("4. Save & Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();  // consume newline

            switch (choice) {
                case 1 -> addStudent(sc);
                case 2 -> addCourse(sc);
                case 3 -> printReport(sc);
                case 4 -> {
                    saveData();
                    System.out.println("Data saved. Exiting...");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 4);
        sc.close();
    }

    // ---------- Add Student ----------
    private static void addStudent(Scanner sc) {
        try {
            System.out.print("Enter Student ID: ");
            int id = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Type (U for Undergraduate / P for Postgraduate): ");
            char type = sc.nextLine().toUpperCase().charAt(0);

            if (type == 'U') {
                System.out.print("Enter Scholarship amount: ");
                double scholarship = sc.nextDouble();
                sc.nextLine(); // consume newline
                studentList.add(new UndergraduateStudent(id, name, scholarship));
                System.out.println("Undergraduate student added!");
            } else if (type == 'P') {
                System.out.print("Enter Research Topic: ");
                String topic = sc.nextLine();
                studentList.add(new PostgraduateStudent(id, name, topic));
                System.out.println("Postgraduate student added!");
            } else {
                System.out.println("Invalid type!");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Try again.");
            sc.nextLine(); // clear buffer
        }
    }

    // ---------- Add Course ----------
    private static void addCourse(Scanner sc) {
        try {
            System.out.print("Enter Student ID: ");
            int id = sc.nextInt();
            sc.nextLine();
            Student student = findStudent(id);

            System.out.print("Enter Course Name: ");
            String courseName = sc.nextLine();
            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();
            sc.nextLine();

            student.addCourse(courseName, marks);
            System.out.println("Course added successfully!");
        } catch (InvalidStudentIDException e) {
            System.out.println(e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Try again.");
            sc.nextLine();
        }
    }

    // ---------- Print Report Card ----------
    private static void printReport(Scanner sc) {
        try {
            System.out.print("Enter Student ID: ");
            int id = sc.nextInt();
            sc.nextLine();
            Student student = findStudent(id);
            student.calculateGrade();
            student.print();
        } catch (InvalidStudentIDException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------- Find Student ----------
    private static Student findStudent(int id) throws InvalidStudentIDException {
        for (Student s : studentList) {
            if (s.getId() == id) return s;
        }
        throw new InvalidStudentIDException("Student ID not found!");
    }

    // ---------- Save Data ----------
    private static void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(studentList);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // ---------- Load Data ----------
    private static void loadData() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            studentList = (List<Student>) in.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}

