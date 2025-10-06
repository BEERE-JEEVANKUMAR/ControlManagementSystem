// ComplaintManagementSystem.java
// A single-file Java project demonstrating OOP and system features

import java.util.*;
import java.time.*;

// ======================== Abstract Class ==========================
abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}

// ======================== Employee Class ==========================
class Employee extends Person {
    private static int empCounter = 100;
    private final int employeeId;

    public Employee(String name, String email) {
        super(name, email);
        this.employeeId = empCounter++;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    @Override
    public void displayInfo() {
        System.out.println("Employee ID: " + employeeId + ", Name: " + name + ", Email: " + email);
    }
}

// ======================== Customer Class ==========================
class Customer extends Person {
    private static int custCounter = 200;
    private final int customerId;

    public Customer(String name, String email) {
        super(name, email);
        this.customerId = custCounter++;
    }

    public int getCustomerId() {
        return customerId;
    }

    @Override
    public void displayInfo() {
        System.out.println("Customer ID: " + customerId + ", Name: " + name + ", Email: " + email);
    }
}

// ======================== Complaint Class ==========================
class Complaint {
    private static int complaintCounter = 1;
    private final int complaintId;
    private final String description;
    private final LocalDate date;
    private String status;
    private Employee assignedEmployee;
    private final Customer customer;

    public Complaint(String description, Customer customer) {
        this.complaintId = complaintCounter++;
        this.description = description;
        this.customer = customer;
        this.status = "Open";
        this.date = LocalDate.now();
    }

    public int getComplaintId() { return complaintId; }
    public String getStatus() { return status; }
    public LocalDate getDate() { return date; }
    public Customer getCustomer() { return customer; }

    public void assignTo(Employee employee) {
        this.assignedEmployee = employee;
        this.status = "In-Progress";
    }

    public void resolve() {
        this.status = "Resolved";
    }

    public void displayComplaint() {
        System.out.println("\nComplaint ID: " + complaintId);
        System.out.println("Description: " + description);
        System.out.println("Date: " + date);
        System.out.println("Status: " + status);
        System.out.println("Customer: " + customer.name);
        if (assignedEmployee != null)
            System.out.println("Assigned To: " + assignedEmployee.name);
    }

    @Override
    protected void finalize() throws Throwable {
        System.out.println("Complaint " + complaintId + " object is garbage collected.");
    }
}

// ======================== ComplaintManager Class ==========================
class ComplaintManager {
    private List<Complaint> complaints = new ArrayList<>();
    private List<Employee> employees = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();

    // Register new complaint
    public void registerComplaint(String desc, Customer customer) {
        Complaint c = new Complaint(desc, customer);
        complaints.add(c);
        System.out.println("Complaint registered successfully. ID: " + c.getComplaintId());
    }

    // Assign complaint
    public void assignComplaint(int complaintId, int empId) throws Exception {
        Complaint complaint = findComplaint(complaintId);
        Employee emp = findEmployee(empId);
        if (complaint == null) throw new Exception("Complaint not found!");
        if (emp == null) throw new Exception("Employee not found!");
        complaint.assignTo(emp);
        System.out.println("Complaint assigned to " + emp.name);
    }

    // Track complaint
    public void trackComplaint(int id) {
        Complaint c = findComplaint(id);
        if (c != null) c.displayComplaint();
        else System.out.println("Complaint not found!");
    }

    // Generate monthly report
    public void generateMonthlyReport() {
        System.out.println("\n=== Monthly Complaint Report ===");
        Map<String, Long> stats = complaints.stream()
                .filter(c -> c.getDate().getMonth() == LocalDate.now().getMonth())
                .collect(
                        LinkedHashMap::new,
                        (map, c) -> map.merge(c.getStatus(), 1L, Long::sum),
                        Map::putAll
                );

        stats.forEach((status, count) -> System.out.println(status + ": " + count));
        System.out.println("Total complaints this month: " + complaints.size());
    }

    // Helper methods
    public void addEmployee(Employee e) { employees.add(e); }
    public void addCustomer(Customer c) { customers.add(c); }

    private Complaint findComplaint(int id) {
        for (Complaint c : complaints)
            if (c.getComplaintId() == id) return c;
        return null;
    }

    private Employee findEmployee(int id) {
        for (Employee e : employees)
            if (e.getEmployeeId() == id) return e;
        return null;
    }

    // JDBC Placeholder
    public void connectToDB() {
        System.out.println("(Optional) JDBC connection to MySQL can be added here.");
    }
}

// ======================== Main System ==========================
public class ComplaintManagementSystem {
    public static void main(String[] args) {
        ComplaintManager manager = new ComplaintManager();
        Scanner sc = new Scanner(System.in);

        // Demo Data
        Employee e1 = new Employee("Alice", "alice@company.com");
        Employee e2 = new Employee("Bob", "bob@company.com");
        Customer c1 = new Customer("John", "john@gmail.com");
        Customer c2 = new Customer("Mary", "mary@gmail.com");

        manager.addEmployee(e1);
        manager.addEmployee(e2);
        manager.addCustomer(c1);
        manager.addCustomer(c2);

        boolean running = true;
        while (running) {
            System.out.println("\n===== Complaint Management System =====");
            System.out.println("1. Register Complaint");
            System.out.println("2. Assign Complaint");
            System.out.println("3. Track Complaint");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Enter customer ID: ");
                        int custId = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter complaint description: ");
                        String desc = sc.nextLine();
                        Customer cust = (custId == c1.getCustomerId()) ? c1 : c2;
                        manager.registerComplaint(desc, cust);
                        break;

                    case 2:
                        System.out.print("Enter complaint ID: ");
                        int compId = sc.nextInt();
                        System.out.print("Enter employee ID: ");
                        int empId = sc.nextInt();
                        manager.assignComplaint(compId, empId);
                        break;

                    case 3:
                        System.out.print("Enter complaint ID: ");
                        int id = sc.nextInt();
                        manager.trackComplaint(id);
                        break;

                    case 4:
                        manager.generateMonthlyReport();
                        break;

                    case 5:
                        running = false;
                        System.out.println("Exiting system...");
                        break;

                    default:
                        System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        sc.close();

        // Force GC for demonstration
        System.gc();
    }
}
