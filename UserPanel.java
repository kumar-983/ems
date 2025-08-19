import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class UserPanel extends JFrame {
    JComboBox<String> eventList;
    JTextField nameField, emailField;
    JButton registerButton;

    public UserPanel() {
        setTitle("User Panel");
        setSize(400, 300);
        setLayout(new FlowLayout());

        eventList = new JComboBox<>();
        nameField = new JTextField(20);
        emailField = new JTextField(20);
        registerButton = new JButton("Register");

        add(new JLabel("Select Event:"));
        add(eventList);
        add(new JLabel("Your Name:"));
        add(nameField);
        add(new JLabel("Your Email:"));
        add(emailField);
        add(registerButton);

        loadEvents();

        registerButton.addActionListener(e -> register());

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

    private void register() {
        String selected = (String) eventList.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No event selected.");
            return;
        }

        int eventId = Integer.parseInt(selected.split(":")[0]);
        String name = nameField.getText();
        String email = emailField.getText();

        System.out.println("Registering user: " + name + ", " + email + " for event ID: " + eventId);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn
                        .prepareStatement("INSERT INTO users (name, email, event_id) VALUES (?, ?, ?)")) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, eventId);

            int rows = ps.executeUpdate();
            System.out.println("Rows inserted: " + rows);

            JOptionPane.showMessageDialog(this, "User registered successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error registering user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
