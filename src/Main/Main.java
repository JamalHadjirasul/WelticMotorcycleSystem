package Main;

import Config.config;
import java.util.*;

public class Main {

    // ---------- VIEW USERS ----------
    public static void viewAllUsers() {
        config db = new config();
        String query = "SELECT * FROM tbl_users";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo users found in the system.");
            return;
        }

        System.out.println("\n===================== USER LIST =====================");
        System.out.printf("%-8s │ %-20s │ %-25s │ %-12s │ %-10s%n",
                "User ID", "Name", "Email", "Role", "Status");
        System.out.println("--------------------------------------------------------------------------");

        records.forEach(row -> System.out.printf("%-8s │ %-20s │ %-25s │ %-12s │ %-10s%n",
                row.get("u_id"),
                row.get("u_name"),
                row.get("u_email"),
                row.get("u_type"),
                row.get("u_status")));

        System.out.println("--------------------------------------------------------------------------");
    }

    // ---------- VIEW CUSTOMERS ----------
    public static void viewCustomers() {
        config db = new config();
        String query = "SELECT * FROM tbl_customer";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo customers found.");
            return;
        }

        System.out.println("\n===================== CUSTOMER LIST =====================");
        System.out.printf("%-8s │ %-20s │ %-15s │ %-30s%n",
                "C_ID", "Name", "Contact", "Address");
        System.out.println("----------------------------------------------------------------------------");

        records.forEach(row -> System.out.printf("%-8s │ %-20s │ %-15s │ %-30s%n",
                row.get("c_id"),
                row.get("c_name"),
                row.get("c_contact"),
                row.get("c_address")));

        System.out.println("----------------------------------------------------------------------------");
    }

    // ---------- VIEW MOTORCYCLES ----------
    public static void viewMotorcycles() {
        config db = new config();
        String query = "SELECT m.*, c.c_name AS owner_name FROM tbl_motorcycles m " +
                       "LEFT JOIN tbl_customer c ON m.c_id = c.c_id";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo motorcycle records found.");
            return;
        }

        System.out.println("\n===================== MOTORCYCLE LIST =====================");
        System.out.printf("%-8s │ %-15s │ %-15s │ %-15s │ %-12s │ %-20s │ %-20s%n",
                "ID", "Model", "Brand", "Plate", "Status", "Assigned Mechanic", "Owner");
        System.out.println("------------------------------------------------------------------------------------------------");

        records.forEach(row -> System.out.printf("%-8s │ %-15s │ %-15s │ %-15s │ %-12s │ %-20s │ %-20s%n",
                row.get("m_id"),
                row.get("m_model"),
                row.get("m_brand"),
                row.get("m_plate"),
                row.get("m_status"),
                row.get("m_assigned_mechanic") == null ? "Unassigned" : row.get("m_assigned_mechanic"),
                row.get("owner_name") == null ? "Unassigned" : row.get("owner_name")));

        System.out.println("------------------------------------------------------------------------------------------------");
    }

    // ---------- VIEW SERVICES ----------
    public static void viewServices() {
        config db = new config();
        String query = "SELECT s.*, m.m_model, m.m_plate, c.c_name AS customer_name, u.u_name AS mechanic_name " +
                       "FROM tbl_service s " +
                       "LEFT JOIN tbl_motorcycles m ON s.m_id = m.m_id " +
                       "LEFT JOIN tbl_customer c ON s.customer_id = c.c_id " +
                       "LEFT JOIN tbl_users u ON s.u_id = u.u_id";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo service records found.");
            return;
        }

        System.out.println("\n===================== SERVICE LIST =====================");
        System.out.printf("%-5s │ %-15s │ %-15s │ %-20s │ %-20s │ %-25s │ %-15s%n",
                "ID", "Motor Model", "Plate", "Customer", "Mechanic", "Issue Description", "Status");
        System.out.println("--------------------------------------------------------------------------------------------------------------");

        records.forEach(row -> System.out.printf("%-5s │ %-15s │ %-15s │ %-20s │ %-20s │ %-25s │ %-15s%n",
                row.get("service_id"),
                row.get("m_model"),
                row.get("m_plate"),
                row.get("customer_name"),
                row.get("mechanic_name"),
                row.get("issue_description"),
                row.get("service_status")));

        System.out.println("--------------------------------------------------------------------------------------------------------------");
    }

    // ---------- MAIN FUNCTION ----------
    public static void main(String[] args) {
        config db = new config();
        config.connectDB();
        Scanner sc = new Scanner(System.in);
        int option;
        char again;

        do {
            System.out.println("\n====== WELTIC MOTORCYCLE SYSTEM ======");
            System.out.println("1. Login");
            System.out.println("2. Register User");
            System.out.println("3. Register Customer");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            option = sc.nextInt();

            switch (option) {
                // ---------- LOGIN ----------
                case 1:
                    System.out.print("Enter Email: ");
                    String email = sc.next();
                    System.out.print("Enter Password: ");
                    String password = sc.next();

                    List<Map<String, Object>> userData = db.fetchRecords(
                            "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?", email, password);

                    if (userData.isEmpty()) {
                        System.out.println("Invalid login credentials.");
                        break;
                    }

                    Map<String, Object> user = userData.get(0);
                    String role = user.get("u_type").toString();
                    String status = user.get("u_status").toString();

                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("Your account is pending approval.");
                        break;
                    }

                    System.out.println("Login successful! Welcome " + role + " " + user.get("u_name") + ".");

                    // ---------- DASHBOARD ----------
                    switch (role.toLowerCase()) {
                        case "admin":
                            adminDashboard(db, sc);
                            break;
                        case "staff":
                            staffDashboard(db, sc);
                            break;
                        case "mechanic":
                            mechanicDashboard(db, sc, user);
                            break;
                        default:
                            System.out.println("Invalid role.");
                    }
                    break;

                // ---------- REGISTER USER ----------
                case 2:
                    registerUser(db, sc);
                    break;

                // ---------- REGISTER CUSTOMER ----------
                case 3:
                    registerCustomer(db, sc);
                    break;

                case 4:
                    System.out.println("Thank you for using Weltic Motorcycle System.");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            again = sc.next().charAt(0);

        } while (again == 'Y' || again == 'y');

        System.out.println("Program ended. Goodbye!");
    }

    // ---------- REGISTER USER ----------
    private static void registerUser(config db, Scanner sc) {
        System.out.print("Enter Full Name: ");
        String name = sc.next();
        System.out.print("Enter Email: ");
        String newEmail = sc.next();

        while (!db.fetchRecords("SELECT * FROM tbl_users WHERE u_email = ?", newEmail).isEmpty()) {
            System.out.print("Email already exists. Enter another email: ");
            newEmail = sc.next();
        }

        System.out.print("Select Role (1 - Admin | 2 - Staff | 3 - Mechanic): ");
        int roleOpt = sc.nextInt();
        String roleName = (roleOpt == 1) ? "Admin" : (roleOpt == 2) ? "Staff" : "Mechanic";

        System.out.print("Enter Password: ");
        String newPass = sc.next();

        String insertUser = "INSERT INTO tbl_users(u_name, u_email, u_type, u_status, u_pass) VALUES (?,?,?,?,?)";
        db.addRecord(insertUser, name, newEmail, roleName, "Pending", newPass);
        System.out.println("Registration successful. Please wait for admin approval.");
    }

    // ---------- REGISTER CUSTOMER ----------
    private static void registerCustomer(config db, Scanner sc) {
        System.out.print("Enter Customer Name: ");
        String cName = sc.next();
        System.out.print("Enter Contact Number: ");
        String cContact = sc.next();
        sc.nextLine();
        System.out.print("Enter Address: ");
        String cAddress = sc.nextLine();

        String insertCustomer = "INSERT INTO tbl_customer(c_name, c_contact, c_address) VALUES (?,?,?)";
        db.addRecord(insertCustomer, cName, cContact, cAddress);
        System.out.println("Customer added successfully.");
    }

    // ---------- ADMIN DASHBOARD ----------
    private static void adminDashboard(config db, Scanner sc) {
        System.out.println("\n--- ADMIN DASHBOARD ---");
        System.out.println("1. View Users");
        System.out.println("2. Approve Users");
        System.out.println("3. View Motorcycles");
        System.out.println("4. Add Motorcycle");
        System.out.println("5. Remove Motorcycle");
        System.out.println("6. Assign Motorcycle to Mechanic");
        System.out.println("7. Manage Users");
        System.out.println("8. View Customers");
        System.out.println("9. Logout");
        System.out.print("Select an action: ");
        int choice = sc.nextInt();

        switch (choice) {
            case 1: viewAllUsers(); break;
            case 2:
                viewAllUsers();
                System.out.print("Enter User ID to approve: ");
                int approveId = sc.nextInt();
                db.updateRecord("UPDATE tbl_users SET u_status = 'Approved' WHERE u_id = ?", approveId);
                System.out.println("User approved successfully.");
                break;
            case 3: viewMotorcycles(); break;
            case 4:
                addMotorcycle(db, sc); break;
            case 5:
                removeMotorcycle(db, sc); break;
            case 6:
                assignMotorcycleToMechanic(db, sc); break;
            case 7:
                manageUsers(db, sc); break;
            case 8:
                viewCustomers(); break;
            case 9: System.out.println("Logging out..."); break;
            default: System.out.println("Invalid option."); break;
        }
    }

    // ---------- STAFF DASHBOARD ----------
    private static void staffDashboard(config db, Scanner sc) {
        System.out.println("\n--- STAFF DASHBOARD ---");
        System.out.println("1. View Motorcycles");
        System.out.println("2. Add Motorcycle");
        System.out.println("3. View Customers");
        System.out.println("4. Logout");
        System.out.print("Select an action: ");
        int choice = sc.nextInt();

        switch (choice) {
            case 1: viewMotorcycles(); break;
            case 2: addMotorcycle(db, sc); break;
            case 3: viewCustomers(); break;
            case 4: System.out.println("Logging out..."); break;
            default: System.out.println("Invalid option."); break;
        }
    }

    // ---------- MECHANIC DASHBOARD ----------
    private static void mechanicDashboard(config db, Scanner sc, Map<String, Object> user) {
        System.out.println("\n--- MECHANIC DASHBOARD ---");
        System.out.println("1. View Assigned Motorcycles");
        System.out.println("2. Add Service Record");
        System.out.println("3. Update Service Status");
        System.out.println("4. View Services");
        System.out.println("5. Logout");
        System.out.print("Select an action: ");
        int choice = sc.nextInt();

        switch (choice) {
            case 1:
                String sql = "SELECT * FROM tbl_motorcycles WHERE m_assigned_mechanic = ?";
                List<Map<String,Object>> motos = db.fetchRecords(sql, user.get("u_name"));
                if(motos.isEmpty()) System.out.println("No motorcycles assigned.");
                else motos.forEach(row -> System.out.printf("%s - %s (%s)\n", row.get("m_id"), row.get("m_model"), row.get("m_status")));
                break;
            case 2: addServiceRecord(db, sc, user); break;
            case 3: updateServiceStatus(db, sc); break;
            case 4: viewServices(); break;
            case 5: System.out.println("Logging out..."); break;
            default: System.out.println("Invalid option."); break;
        }
    }

    // ---------- ADD MOTORCYCLE ----------
    private static void addMotorcycle(config db, Scanner sc) {
        sc.nextLine();
        System.out.print("Enter Model: "); String model = sc.nextLine();
        System.out.print("Enter Brand: "); String brand = sc.nextLine();
        System.out.print("Enter Plate: "); String plate = sc.nextLine();

        viewCustomers();
        System.out.print("Enter Customer ID to assign: "); int cId = sc.nextInt();

        String insert = "INSERT INTO tbl_motorcycles(m_model, m_brand, m_plate, m_status, c_id) VALUES (?,?,?,?,?)";
        db.addRecord(insert, model, brand, plate, "Available", cId);
        System.out.println("Motorcycle added successfully.");
    }

    private static void removeMotorcycle(config db, Scanner sc) {
        viewMotorcycles();
        System.out.print("Enter Motorcycle ID to remove: ");
        int mId = sc.nextInt();
        db.updateRecord("DELETE FROM tbl_motorcycles WHERE m_id = ?", mId);
        System.out.println("Motorcycle removed successfully.");
    }

    private static void assignMotorcycleToMechanic(config db, Scanner sc) {
        viewMotorcycles();
        System.out.print("Enter Motorcycle ID to assign: ");
        int motoId = sc.nextInt();

        viewAllUsers();
        System.out.print("Enter Mechanic ID to assign: ");
        int mechId = sc.nextInt();

        List<Map<String,Object>> mechData = db.fetchRecords("SELECT u_name FROM tbl_users WHERE u_id = ? AND u_type='Mechanic'", mechId);
        if(mechData.isEmpty()) System.out.println("Invalid mechanic ID.");
        else {
            String mechName = mechData.get(0).get("u_name").toString();
            db.updateRecord("UPDATE tbl_motorcycles SET m_assigned_mechanic = ? WHERE m_id = ?", mechName, motoId);
            System.out.println("Motorcycle assigned to mechanic: " + mechName);
        }
    }

    private static void manageUsers(config db, Scanner sc) {
        viewAllUsers();
        System.out.println("1. Approve User\n2. Deactivate User\n3. Delete User");
        System.out.print("Select option: "); int opt = sc.nextInt();
        System.out.print("Enter User ID: "); int uId = sc.nextInt();

        switch(opt) {
            case 1: db.updateRecord("UPDATE tbl_users SET u_status='Approved' WHERE u_id=?", uId); break;
            case 2: db.updateRecord("UPDATE tbl_users SET u_status='Deactivated' WHERE u_id=?", uId); break;
            case 3: db.updateRecord("DELETE FROM tbl_users WHERE u_id=?", uId); break;
            default: System.out.println("Invalid option."); return;
        }
        System.out.println("Operation successful.");
    }

    // ---------- SERVICE FUNCTIONS ----------
    private static void addServiceRecord(config db, Scanner sc, Map<String,Object> user) {
        viewMotorcycles();
        System.out.print("Enter Motorcycle ID: "); int mId = sc.nextInt();

        viewCustomers();
        System.out.print("Enter Customer ID: "); int cId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Issue Description: "); String issue = sc.nextLine();
        String insert = "INSERT INTO tbl_service(m_id, u_id, customer_id, issue_description, service_status) VALUES (?,?,?,?,?)";
        db.addRecord(insert, mId, user.get("u_id"), cId, issue, "Pending");
        System.out.println("Service record added successfully.");
    }

    private static void updateServiceStatus(config db, Scanner sc) {
        viewServices();
        System.out.print("Enter Service ID to update: "); int sId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter new status (Pending/In Repair/Fixed/Returned): "); String status = sc.nextLine();
        db.updateRecord("UPDATE tbl_service SET service_status=? WHERE service_id=?", status, sId);
        System.out.println("Service status updated.");
    }
}
