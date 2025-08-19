import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        String[] options = { "Admin", "User" };
        int choice = JOptionPane.showOptionDialog(null, "Choose Role", "Event Management System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            new AdminPanel();
        } else {
            new UserPanel();
        }
    }
}
