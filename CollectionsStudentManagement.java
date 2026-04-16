import java.sql.*;
import java.util.Scanner;

public class CollectionsStudentManagement {
    static Connection con;

    // Auto connect method
    static void connectDB() {
        try {
            String url = "jdbc:mysql://localhost:3306/college?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String password = "shanidhya";

            con = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Database Connected!");
        } catch (Exception e) {
            System.out.println("❌ DB Connection Failed: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        connectDB();
        Scanner sc = new Scanner(System.in);

        while (true) {
            try {
                showMainMenu();
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1: addStudent(sc); break;
                    case 2: viewStudents(); break;
                    case 3: deleteStudent(sc); break;
                    case 4: manageCourses(sc); break;
                    case 5: manageEnrollments(sc); break;
                    case 6: viewAllData(); break;
                    case 7:
                        closeConnection();
                        System.out.println("👋 Exiting...");
                        return;
                    default:
                        System.out.println("❌ Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                sc.nextLine();
            }
        }
    }

    static void showMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🎓 STUDENT MANAGEMENT SYSTEM");
        System.out.println("=".repeat(50));
        System.out.println("1. ➕ Add Student");
        System.out.println("2. 📋 View Students");
        System.out.println("3. 🗑️  Delete Student");
        System.out.println("4. 📚 Manage Courses");
        System.out.println("5. 📝 Manage Enrollments");
        System.out.println("6. 📊 View All Data");
        System.out.println("7. 🚪 Exit");
        System.out.print("Enter choice: ");
    }

    // === STUDENT METHODS ===
    static void addStudent(Scanner sc) throws SQLException {
        System.out.print("Enter Student ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (studentExists(id)) {
            System.out.println("❌ Student ID already exists!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        String sql = "INSERT INTO students (id, name, email) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.executeUpdate();
            System.out.println("✅ Student added!");
        }
    }

    static boolean studentExists(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static void viewStudents() throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students ORDER BY id")) {

            System.out.println("\n📋 STUDENTS (" + getCount("students") + ")");
            System.out.println("-".repeat(60));
            System.out.printf("%-5s | %-20s | %-25s%n", "ID", "NAME", "EMAIL");
            System.out.println("-".repeat(60));

            while (rs.next()) {
                System.out.printf("%-5d | %-20s | %-25s%n",
                    rs.getInt("id"), rs.getString("name"), rs.getString("email"));
            }
        }
    }

    static void deleteStudent(Scanner sc) throws SQLException {
        System.out.print("Enter Student ID to delete: ");
        int id = sc.nextInt();

        // Check enrollments first
        if (hasEnrollments(id)) {
            System.out.println("❌ Cannot delete! Student has active enrollments.");
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Student deleted!");
            } else {
                System.out.println("❌ Student not found!");
            }
        }
    }

    // === COURSE METHODS ===
    static void manageCourses(Scanner sc) throws SQLException {
        while (true) {
            System.out.println("\n📚 COURSE MANAGEMENT");
            System.out.println("1. Add Course");
            System.out.println("2. View Courses");
            System.out.println("3. Delete Course");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addCourse(sc); break;
                case 2: viewCourses(); break;
                case 3: deleteCourse(sc); break;
                case 4: return;
                default: System.out.println("❌ Invalid!");
            }
        }
    }

    static void addCourse(Scanner sc) throws SQLException {
        System.out.print("Enter Course ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (courseExists(id)) {
            System.out.println("❌ Course ID already exists!");
            return;
        }

        System.out.print("Enter Course Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Credits: ");
        int credits = sc.nextInt();

        String sql = "INSERT INTO courses (id, name, credits) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, credits);
            ps.executeUpdate();
            System.out.println("✅ Course added!");
        }
    }

    static void viewCourses() throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM courses ORDER BY id")) {

            System.out.println("\n📚 COURSES (" + getCount("courses") + ")");
            System.out.println("-".repeat(60));
            System.out.printf("%-5s | %-25s | %-8s%n", "ID", "COURSE", "CREDITS");
            System.out.println("-".repeat(60));

            while (rs.next()) {
                System.out.printf("%-5d | %-25s | %-8d%n",
                    rs.getInt("id"), rs.getString("name"), rs.getInt("credits"));
            }
        }
    }

    static void deleteCourse(Scanner sc) throws SQLException {
        System.out.print("Enter Course ID to delete: ");
        int id = sc.nextInt();

        if (hasCourseEnrollments(id)) {
            System.out.println("❌ Cannot delete! Course has active enrollments.");
            return;
        }

        String sql = "DELETE FROM courses WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Course deleted!");
            } else {
                System.out.println("❌ Course not found!");
            }
        }
    }

    // === ENROLLMENT METHODS ===
    static void manageEnrollments(Scanner sc) throws SQLException {
        while (true) {
            System.out.println("\n📝 ENROLLMENT MANAGEMENT");
            System.out.println("1. Enroll Student");
            System.out.println("2. View Enrollments");
            System.out.println("3. Drop Enrollment");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: enrollStudent(sc); break;
                case 2: viewEnrollments(); break;
                case 3: dropEnrollment(sc); break;
                case 4: return;
                default: System.out.println("❌ Invalid!");
            }
        }
    }

    static void enrollStudent(Scanner sc) throws SQLException {
        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();
        if (!studentExists(studentId)) {
            System.out.println("❌ Student not found!");
            return;
        }

        System.out.print("Enter Course ID: ");
        int courseId = sc.nextInt();
        if (!courseExists(courseId)) {
            System.out.println("❌ Course not found!");
            return;
        }

        if (enrollmentExists(studentId, courseId)) {
            System.out.println("❌ Student already enrolled in this course!");
            return;
        }

        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
            System.out.println("✅ Student enrolled successfully!");
        }
    }

    static void viewEnrollments() throws SQLException {
        String sql = """
            SELECT e.*, s.name as student_name, c.name as course_name, c.credits
            FROM enrollments e
            JOIN students s ON e.student_id = s.id
            JOIN courses c ON e.course_id = c.id
            ORDER BY s.name, c.name
            """;

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n📝 ENROLLMENTS (" + getCount("enrollments") + ")");
            System.out.println("-".repeat(90));
            System.out.printf("%-5s | %-15s | %-25s | %-10s%n", "ID", "STUDENT", "COURSE", "CREDITS");
            System.out.println("-".repeat(90));

            while (rs.next()) {
                System.out.printf("%-5d | %-15s | %-25s | %-10d%n",
                    rs.getInt("enrollment_id"),
                    rs.getString("student_name"),
                    rs.getString("course_name"),
                    rs.getInt("credits"));
            }
        }
    }

    static void dropEnrollment(Scanner sc) throws SQLException {
        System.out.print("Enter Enrollment ID to drop: ");
        int enrollmentId = sc.nextInt();

        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Enrollment dropped!");
            } else {
                System.out.println("❌ Enrollment not found!");
            }
        }
    }

    // === HELPER METHODS ===
    static void viewAllData() throws SQLException {
        System.out.println("\n📊 COMPLETE SYSTEM OVERVIEW");
        viewStudents();
        System.out.println();
        viewCourses();
        System.out.println();
        viewEnrollments();
    }

    static int getCount(String table) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    static boolean courseExists(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static boolean enrollmentExists(int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static boolean hasEnrollments(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static boolean hasCourseEnrollments(int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static void closeConnection() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("❌ Error closing connection: " + e.getMessage());
        }
    }
}