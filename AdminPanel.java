import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminPanel extends JFrame {
    JTextField titleField, dateField;
    JTextArea descField;
    JButton addButton, deleteEventButton, viewUsersButton, deleteUserButton;
    JComboBox<String> eventList, userList;
    JTextArea userDisplay;

    public AdminPanel() {
        setTitle("Admin Panel");
        setSize(500, 600);
        setLayout(new FlowLayout());

        titleField = new JTextField(20);
        descField = new JTextArea(5, 20);
        dateField = new JTextField(10); // Format: YYYY-MM-DD
        addButton = new JButton("Add Event");
        deleteEventButton = new JButton("Delete Selected Event");
        viewUsersButton = new JButton("View Registered Users");
        deleteUserButton = new JButton("Delete Selected User");

        eventList = new JComboBox<>();
        userList = new JComboBox<>();
        userDisplay = new JTextArea(10, 40);
        userDisplay.setEditable(false);

        add(new JLabel("Event Title:"));
        add(titleField);
        add(new JLabel("Description:"));
        add(new JScrollPane(descField));
        add(new JLabel("Date (YYYY-MM-DD):"));
        add(dateField);
        add(addButton);
        add(new JLabel("Select Event:"));
        add(eventList);
        add(deleteEventButton);
        add(viewUsersButton);
        add(new JLabel("Registered Users:"));
        add(userList);
        add(deleteUserButton);
        add(new JScrollPane(userDisplay));

        loadEvents();

        addButton.addActionListener(e -> addEvent());
        deleteEventButton.addActionListener(e -> deleteEvent());
        viewUsersButton.addActionListener(e -> loadUsers());
        deleteUserButton.addActionListener(e -> deleteUser());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void loadEvents() {
        eventList.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT id, title FROM events")) {
            while (rs.next()) {
                eventList.addItem(rs.getInt("id") + ": " + rs.getString("title"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading events: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addEvent() {
        String title = titleField.getText();
        String desc = descField.getText();
        String date = dateField.getText();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn
                        .prepareStatement("INSERT INTO events (title, description, date) VALUES (?, ?, ?)")) {

            ps.setString(1, title);
            ps.setString(2, desc);
            ps.setDate(3, Date.valueOf(date));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Event added successfully!");
            loadEvents();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteEvent() {
        String selected = (String) eventList.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No event selected.");
            return;
        }

        int id = Integer.parseInt(selected.split(":")[0]);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM events WHERE id = ?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Event deleted successfully!");
            loadEvents();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        userList.removeAllItems();
        userDisplay.setText("");

        String selected = (String) eventList.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No event selected.");
            return;
        }

        int eventId = Integer.parseInt(selected.split(":")[0]);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT id, name, email FROM users WHERE event_id = ?")) {

            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                int userId = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                userList.addItem(userId + ": " + name);
                sb.append("ID: ").append(userId).append(", Name: ").append(name)
                        .append(", Email: ").append(email).append("\n");
            }

            userDisplay.setText(sb.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteUser() {
        String selectedUser = (String) userList.getSelectedItem();
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this, "No user selected.");
            return;
        }

        int userId = Integer.parseInt(selectedUser.split(":")[0]);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {

            ps.setInt(1, userId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "User deleted successfully!");
            loadUsers();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
