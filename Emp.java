import java.sql.*;
import java.util.Scanner;

public class Emp {
    private static final String URL = "jdbc:mysql://localhost:3306/mits";
    private static final String USER = "root";
    private static final String PASSWORD = "Deva@9347";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner scnr = new Scanner(System.in)) {
            createTableIfNeeded(conn);

            while (true) {
                printMenu();
                int choice = readInt(scnr, "Enter choice: ");

                switch (choice) {
                    case 1:
                        addEmployee(conn, scnr);
                        break;
                    case 2:
                        displayEmployees(conn);
                        break;
                    case 3:
                        updateSalary(conn, scnr);
                        break;
                    case 4:
                        deleteEmployee(conn, scnr);
                        break;
                    case 5:
                        displayColumnDetails(conn);
                        break;
                    case 6:
                        System.out.println("Exiting program.");
                        return;
                    default:
                        System.out.println("Invalid choice. Please select 1-6.");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTableIfNeeded(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS emp2 ("
                + "emp_id INT PRIMARY KEY, "
                + "emp_name VARCHAR(50), "
                + "emp_jobroll VARCHAR(50), "
                + "emp_hire DATE, "
                + "salary INT)";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static void printMenu() {
        System.out.println("1. Add employee");
        System.out.println("2. Display Emp Details");
        System.out.println("3. Update salary");
        System.out.println("4. Delete Employees");
        System.out.println("5. Display column Details");
        System.out.println("6. Exit");
    }

    private static int readInt(Scanner scnr, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scnr.hasNextInt()) {
                int value = scnr.nextInt();
                scnr.nextLine();
                return value;
            }
            System.out.println("Please enter a valid integer.");
            scnr.nextLine();
        }
    }

    private static String readString(Scanner scnr, String prompt) {
        System.out.print(prompt);
        return scnr.nextLine().trim();
    }

    private static void addEmployee(Connection conn, Scanner scnr) {
        int empId = readInt(scnr, "Enter emp_id: ");
        String empName = readString(scnr, "Enter emp_name: ");
        String empJobroll = readString(scnr, "Enter emp_jobroll: ");
        String hireDate = readString(scnr, "Enter emp_hire (YYYY-MM-DD): ");
        int salary = readInt(scnr, "Enter salary: ");

        String sql = "INSERT INTO emp2 (emp_id, emp_name, emp_jobroll, emp_hire, salary) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setString(2, empName);
            ps.setString(3, empJobroll);
            ps.setDate(4, Date.valueOf(hireDate));
            ps.setInt(5, salary);
            int count = ps.executeUpdate();
            System.out.println(count + " employee added successfully.");
        } catch (SQLException e) {
            System.err.println("Unable to add employee: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid date format. Use YYYY-MM-DD.");
        }
    }

    private static void displayEmployees(Connection conn) {
        String sql = "SELECT emp_id, emp_name, emp_jobroll, emp_hire, salary FROM emp2";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d, Name: %s, Jobroll: %s, Hire: %s, Salary: %d%n",
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("emp_jobroll"),
                        rs.getDate("emp_hire"),
                        rs.getInt("salary"));
            }
            if (!found) {
                System.out.println("No employee records found.");
            }
        } catch (SQLException e) {
            System.err.println("Unable to retrieve employees: " + e.getMessage());
        }
    }

    private static void updateSalary(Connection conn, Scanner scnr) {
        int empId = readInt(scnr, "Enter emp_id to update: ");
        int salary = readInt(scnr, "Enter new salary: ");

        String sql = "UPDATE emp2 SET salary = ? WHERE emp_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salary);
            ps.setInt(2, empId);
            int count = ps.executeUpdate();
            if (count > 0) {
                System.out.println("Salary updated successfully.");
            } else {
                System.out.println("Employee not found.");
            }
        } catch (SQLException e) {
            System.err.println("Unable to update salary: " + e.getMessage());
        }
    }

    private static void deleteEmployee(Connection conn, Scanner scnr) {
        int empId = readInt(scnr, "Enter emp_id to delete: ");

        String sql = "DELETE FROM emp2 WHERE emp_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            int count = ps.executeUpdate();
            if (count > 0) {
                System.out.println("Employee deleted successfully.");
            } else {
                System.out.println("Employee not found.");
            }
        } catch (SQLException e) {
            System.err.println("Unable to delete employee: " + e.getMessage());
        }
    }

    private static void displayColumnDetails(Connection conn) {
        String sql = "SELECT * FROM emp2 LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            System.out.println("Column details for emp2:");
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%d. %s - %s%n", i, meta.getColumnName(i), meta.getColumnTypeName(i));
            }
        } catch (SQLException e) {
            System.err.println("Unable to read column details: " + e.getMessage());
        }
    }
}
