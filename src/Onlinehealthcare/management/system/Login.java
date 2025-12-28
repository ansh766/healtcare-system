package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame implements ActionListener {

    JTextField textUsername;
    JPasswordField textPassword;
    JComboBox<User.UserRole> roleComboBox;
    JButton bLogin, bCancel, bRegister;

    Login() {
        setTitle("Healthcare Management System - Login");

        JLabel labelUser = new JLabel("Username:");
        labelUser.setBounds(40, 30, 100, 30);
        labelUser.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(labelUser);

        textUsername = new JTextField();
        textUsername.setBounds(150, 30, 150, 30);
        add(textUsername);

        JLabel labelPass = new JLabel("Password:");
        labelPass.setBounds(40, 80, 100, 30);
        labelPass.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(labelPass);

        textPassword = new JPasswordField();
        textPassword.setBounds(150, 80, 150, 30);
        add(textPassword);

        JLabel labelRole = new JLabel("Role:");
        labelRole.setBounds(40, 130, 100, 30);
        labelRole.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(labelRole);

        roleComboBox = new JComboBox<>(User.UserRole.values());
        roleComboBox.setBounds(150, 130, 150, 30);
        roleComboBox.setFont(new Font("Tahoma", Font.BOLD, 12));
        add(roleComboBox);

        bLogin = new JButton("Login");
        bLogin.setBounds(40, 190, 120, 30);
        bLogin.setBackground(Color.BLACK);
        bLogin.setForeground(Color.WHITE);
        bLogin.addActionListener(this);
        add(bLogin);

        bRegister = new JButton("Register");
        bRegister.setBounds(180, 190, 120, 30);
        bRegister.setBackground(new Color(0, 123, 255));
        bRegister.setForeground(Color.WHITE);
        bRegister.addActionListener(this);
        add(bRegister);

        bCancel = new JButton("Cancel");
        bCancel.setBounds(110, 240, 120, 30);
        bCancel.setBackground(Color.RED);
        bCancel.setForeground(Color.WHITE);
        bCancel.addActionListener(this);
        add(bCancel);

        getContentPane().setBackground(new Color(109, 164, 170));
        setLayout(null);
        setSize(400, 350);
        setLocation(500, 300);
        setVisible(true);
    }

    private void showMessage(String message, Color bgColor, Color textColor, String title) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        JLabel label = new JLabel(message);
        label.setForeground(textColor);
        label.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(label);
        JOptionPane.showMessageDialog(null, panel, title, JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bLogin) {
            String username = textUsername.getText().trim();
            String password = new String(textPassword.getPassword()).trim();
            User.UserRole selectedRole = (User.UserRole) roleComboBox.getSelectedItem();

            if(username.isEmpty() || password.isEmpty()) {
                showMessage("Please enter both username and password", Color.RED, Color.WHITE, "Error");
                return;
            }

            try {
                Conn c = new Conn();
                String query = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ? AND is_active = 1";
                PreparedStatement pst = c.connection.prepareStatement(query);
                pst.setString(1, username);
                pst.setString(2, password);
                pst.setString(3, selectedRole.name());
                
                ResultSet rs = pst.executeQuery();

                if(rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getString("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setRole(User.UserRole.valueOf(rs.getString("role")));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setActive(rs.getBoolean("is_active"));
                    
                    SessionManager.getInstance().login(user);
                    
                    showMessage("Login Successful! Welcome " + user.getRole().getDisplayName(), 
                              new Color(0, 255, 255), Color.RED, "Success");
                    
                    redirectBasedOnRole(user.getRole());
                    setVisible(false);
                } else {
                    showMessage("Invalid credentials or inactive account", Color.RED, Color.WHITE, "Error");
                }

            } catch(Exception ex) {
                ex.printStackTrace();
                showMessage("Database connection error", Color.RED, Color.WHITE, "Error");
            }

        } else if (e.getSource() == bRegister) {
            new UserRegistration();
            setVisible(false);
        } else if (e.getSource() == bCancel) {
            System.exit(0);
        }
    }
    
    private void redirectBasedOnRole(User.UserRole role) {
        switch (role) {
            case ADMIN:
                new AdminDashboard();
                break;
            case DOCTOR:
                new DoctorDashboard();
                break;
            case PATIENT:
                new PatientDashboard();
                break;
            case RECEPTIONIST:
                new Reception();
                break;
            default:
                new Reception();
                break;
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}
