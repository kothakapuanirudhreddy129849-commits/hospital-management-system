import java.sql.*;
import java.util.Scanner;

public class HospitalManagement {

    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root"; // Change this
    static final String PASSWORD = "yourpassword"; // Change this

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connected to MySQL Database!");

            while (true) {
                System.out.println("\n=== Hospital Management System ===");
                System.out.println("1. Add Doctor");
                System.out.println("2. Add Patient");
                System.out.println("3. View Doctors");
                System.out.println("4. View Patients");
                System.out.println("5. Discharge Patient");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1: addDoctor(); break;
                    case 2: addPatient(); break;
                    case 3: viewDoctors(); break;
                    case 4: viewPatients(); break;
                    case 5: dischargePatient(); break;
                    case 6:
                        System.out.println("👋 Exiting...");
                        con.close();
                        System.exit(0);
                    default:
                        System.out.println("❌ Invalid choice.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addDoctor() throws SQLException {
        System.out.print("Enter Doctor Name: ");
        sc.nextLine(); // consume newline
        String name = sc.nextLine();
        System.out.print("Enter Specialization: ");
        String spec = sc.nextLine();
        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Doctor (name, specialization, phone) VALUES (?, ?, ?)");
        ps.setString(1, name);
        ps.setString(2, spec);
        ps.setString(3, phone);
        ps.executeUpdate();
        System.out.println("✅ Doctor added successfully!");
    }


    public static void addPatient() throws SQLException {
        System.out.print("Enter Patient Name: ");
        sc.nextLine();
        String name = sc.nextLine();
        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Disease: ");
        String disease = sc.nextLine();
        System.out.print("Enter Doctor ID: ");
        int doctorId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Room No: ");
        String roomNo = sc.nextLine();

        PreparedStatement check = con.prepareStatement("SELECT status FROM Room WHERE room_no=?");
        check.setString(1, roomNo);
        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            String status = rs.getString("status");
            if (!status.equalsIgnoreCase("Available")) {
                System.out.println("❌ Room not available!");
                return;
            }
        } else {
            System.out.println("❌ Room not found!");
            return;
        }
        
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Patient (name, age, disease, doctor_id, room_no) VALUES (?, ?, ?, ?, ?)");
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, disease);
        ps.setInt(4, doctorId);
        ps.setString(5, roomNo);
        ps.executeUpdate();

        PreparedStatement update = con.prepareStatement("UPDATE Room SET status='Occupied' WHERE room_no=?");
        update.setString(1, roomNo);
        update.executeUpdate();

        System.out.println("✅ Patient added and room assigned!");
    }


    public static void viewDoctors() throws SQLException {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM Doctor");
        System.out.println("\n--- Doctor List ---");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " | " + rs.getString(2) + " | " +
                    rs.getString(3) + " | " + rs.getString(4));
        }
    }

    public static void viewPatients() throws SQLException {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM Patient");
        System.out.println("\n--- Patient List ---");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " | " + rs.getString(2) + " | Age: " + rs.getInt(3) +
                    " | Disease: " + rs.getString(4) + " | Doctor ID: " + rs.getInt(5) + " | Room: " + rs.getString(6));
        }
    }


    public static void dischargePatient() throws SQLException {
        System.out.print("Enter Patient ID to discharge: ");
        int pid = sc.nextInt();

        PreparedStatement ps = con.prepareStatement("SELECT room_no FROM Patient WHERE patient_id=?");
        ps.setInt(1, pid);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            String roomNo = rs.getString("room_no");

            PreparedStatement del = con.prepareStatement("DELETE FROM Patient WHERE patient_id=?");
            del.setInt(1, pid);
            del.executeUpdate();

            PreparedStatement update = con.prepareStatement("UPDATE Room SET status='Available' WHERE room_no=?");
            update.setString(1, roomNo);
            update.executeUpdate();

            System.out.println("✅ Patient discharged and room released!");
        } else {
            System.out.println("❌ Patient not found!");
        }
    }
}

