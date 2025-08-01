package food;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.*;
import javax.swing.JTable;
import javax.swing.JScrollPane;

// Database Connection Class
class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/food_donation_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Srinivas@5566";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// User Class
class User {
    String name, address, phoneNumber, email;
    List<String> donationHistory = new ArrayList<>();

    public User(String name, String address, String phoneNumber, String email) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public void saveToDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO Users (name, address, phoneNumber, email) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, name);
            stmt.setString(2, address);
            stmt.setString(3, phoneNumber);
            stmt.setString(4, email);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                System.out.println("User ID generated: " + userId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addDonationHistory(String donationDetails) {
        donationHistory.add(donationDetails);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO Donations (userId, donationDetails, donationDate) VALUES ((SELECT id FROM Users WHERE email = ?), ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, donationDetails);
            stmt.setTimestamp(3, new Timestamp(new Date().getTime()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayDonationHistory(JTextArea textArea) {
        StringBuilder history = new StringBuilder();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT donationDetails FROM Donations WHERE userId = (SELECT id FROM Users WHERE email = ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                history.append(rs.getString("donationDetails")).append("\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        textArea.setText(history.length() == 0 ? "No donations made yet." : history.toString());
    }

    public String getContactInfo() {
        return "Name: " + name + "\nAddress: " + address + "\nPhone Number: " + phoneNumber + "\nEmail: " + email;
    }

    public void updateUserDetails(String newName, String newAddress, String newPhoneNumber, String newEmail) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "UPDATE Users SET name = ?, address = ?, phoneNumber = ?, email = ? WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, newName);
            stmt.setString(2, newAddress);
            stmt.setString(3, newPhoneNumber);
            stmt.setString(4, newEmail);
            stmt.setString(5, this.email);
            int updatedRows = stmt.executeUpdate();
            if (updatedRows > 0) {
                this.name = newName;
                this.address = newAddress;
                this.phoneNumber = newPhoneNumber;
                this.email = newEmail;
                System.out.println("User details updated successfully!");
            } else {
                System.out.println("Failed to update user details!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteDonationHistory() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM Donations WHERE userId = (SELECT id FROM Users WHERE email = ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            int deletedRows = stmt.executeUpdate();
            if (deletedRows > 0) {
                donationHistory.clear();
                System.out.println("Donation history deleted successfully!");
            } else {
                System.out.println("No donation history found to delete.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

// GUI Application Class
@SuppressWarnings("serial")
public class FoodDonationApp extends JFrame {
    private User currentUser;
    private boolean isDarkMode = true;

    private JPanel mainPanel;
    private JButton toggleModeButton;

    public FoodDonationApp() {
        setTitle("Food Donation System");
        setSize(700, 550);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout());
        getContentPane().add(mainPanel);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Register / Login", createRegisterPanel());
        tabbedPane.addTab("Donate Food", createDonatePanel());
        tabbedPane.addTab("Receive Food", createReceivePanel());
        tabbedPane.addTab("View History", createHistoryPanel());
        tabbedPane.addTab("Update Details", createUpdateDetailsPanel());
        tabbedPane.addTab("Contact Info", createContactPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        toggleModeButton = new JButton("Toggle Dark Mode");
        toggleModeButton.setToolTipText("Switch between Light and Dark Mode");
        toggleModeButton.addActionListener(e -> toggleDarkMode());
        mainPanel.add(toggleModeButton, BorderLayout.SOUTH);

        applyDarkMode();
        setVisible(true);
    }

    // --- UI Panels (register, donate, receive, etc.) are here ---
    // For clarity, you've already pasted them. Would you like me to split and send them in individual methods?
    // If yes, I’ll paste each method like `createRegisterPanel()`, `createDonatePanel()`, etc., in the next message.

    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        applyDarkMode();
    }

    private void applyDarkMode() {
        mainPanel.setBackground(isDarkMode ? Color.DARK_GRAY : Color.WHITE);
        toggleModeButton.setForeground(isDarkMode ? Color.WHITE : Color.BLACK);
        toggleModeButton.setBackground(isDarkMode ? Color.GRAY : Color.LIGHT_GRAY);
        SwingUtilities.updateComponentTreeUI(this);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodDonationApp::new);
    }
}
