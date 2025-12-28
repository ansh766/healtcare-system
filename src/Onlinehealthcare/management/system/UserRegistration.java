package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.util.UUID;

public class UserRegistration extends JFrame implements ActionListener {
    
    JTextField textUsername, textEmail, textPhone, textFullName;
    JPasswordField textPassword, textConfirmPassword;
    JComboBox<User.UserRole> roleComboBox;
    JButton bRegister, bCancel, bBack;
    
    UserRegistration() {
        setTitle("User Registration - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 450, 500);
        panel.setBackground(new Color(109, 164, 170));
        panel.setLayout(null);
        add(panel);
        
        JLabel titleLabel = new JLabel("USER REGISTRATION");
        titleLabel.setBounds(120, 20, 200, 30);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);
        
        JLabel labelFullName = new JLabel("Full Name:");
        labelFullName.setBounds(30, 70, 100, 25);
        labelFullName.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelFullName.setForeground(Color.WHITE);
        panel.add(labelFullName);
        
        textFullName = new JTextField();
        textFullName.setBounds(150, 70, 200, 25);
        panel.add(textFullName);
        
        JLabel labelUsername = new JLabel("Username:");
        labelUsername.setBounds(30, 110, 100, 25);
        labelUsername.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelUsername.setForeground(Color.WHITE);
        panel.add(labelUsername);
        
        textUsername = new JTextField();
        textUsername.setBounds(150, 110, 200, 25);
        panel.add(textUsername);
        
        JLabel labelEmail = new JLabel("Email:");
        labelEmail.setBounds(30, 150, 100, 25);
        labelEmail.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelEmail.setForeground(Color.WHITE);
        panel.add(labelEmail);
        
        textEmail = new JTextField();
        textEmail.setBounds(150, 150, 200, 25);
        panel.add(textEmail);
        
        JLabel labelPhone = new JLabel("Phone:");
        labelPhone.setBounds(30, 190, 100, 25);
        labelPhone.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPhone.setForeground(Color.WHITE);
        panel.add(labelPhone);
        
        textPhone = new JTextField();
        textPhone.setBounds(150, 190, 200, 25);
        panel.add(textPhone);
        
        JLabel labelRole = new JLabel("Role:");
        labelRole.setBounds(30, 230, 100, 25);
        labelRole.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelRole.setForeground(Color.WHITE);
        panel.add(labelRole);
        
        roleComboBox = new JComboBox<>(User.UserRole.values());
        roleComboBox.setBounds(150, 230, 200, 25);
        panel.add(roleComboBox);
        
        JLabel labelPassword = new JLabel("Password:");
        labelPassword.setBounds(30, 270, 100, 25);
        labelPassword.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPassword.setForeground(Color.WHITE);
        panel.add(labelPassword);
        
        textPassword = new JPasswordField();
        textPassword.setBounds(150, 270, 200, 25);
        panel.add(textPassword);
        
        JLabel labelConfirmPassword = new JLabel("Confirm:");
        labelConfirmPassword.setBounds(30, 310, 100, 25);
        labelConfirmPassword.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelConfirmPassword.setForeground(Color.WHITE);
        panel.add(labelConfirmPassword);
        
        textConfirmPassword = new JPasswordField();
        textConfirmPassword.setBounds(150, 310, 200, 25);
        panel.add(textConfirmPassword);
        
        bRegister = new JButton("Register");
        bRegister.setBounds(80, 370, 100, 30);
        bRegister.setBackground(new Color(0, 123, 255));
        bRegister.setForeground(Color.WHITE);
        bRegister.addActionListener(this);
        panel.add(bRegister);
        
        bBack = new JButton("Back to Login");
        bBack.setBounds(200, 370, 120, 30);
        bBack.setBackground(Color.GRAY);
        bBack.setForeground(Color.WHITE);
        bBack.addActionListener(this);
        panel.add(bBack);
        
        bCancel = new JButton("Cancel");
        bCancel.setBounds(140, 420, 100, 30);
        bCancel.setBackground(Color.RED);
        bCancel.setForeground(Color.WHITE);
        bCancel.addActionListener(this);
        panel.add(bCancel);
        
        setSize(470, 550);
        setLayout(null);
        setLocation(400, 200);
        setVisible(true);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bRegister) {
            registerUser();
        } else if (e.getSource() == bBack) {
            new Login();
            setVisible(false);
        } else if (e.getSource() == bCancel) {
            System.exit(0);
        }
    }
    
    private void registerUser() {
        String fullName = textFullName.getText().trim();
        String username = textUsername.getText().trim();
        String email = textEmail.getText().trim();
        String phone = textPhone.getText().trim();
        String password = new String(textPassword.getPassword());
        String confirmPassword = new String(textConfirmPassword.getPassword());
        User.UserRole role = (User.UserRole) roleComboBox.getSelectedItem();
        
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || 
            phone.isEmpty() || password.isEmpty()) {
            showMessage("Please fill all fields", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        try {
            Conn c = new Conn();
            String checkQuery = "SELECT username FROM users WHERE username = ?";
            PreparedStatement checkStmt = c.connection.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            
            if (checkStmt.executeQuery().next()) {
                showMessage("Username already exists", Color.RED, Color.WHITE, "Error");
                return;
            }
            
            String insertQuery = "INSERT INTO users (user_id, username, password, full_name, email, phone, role, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            PreparedStatement pst = c.connection.prepareStatement(insertQuery);
            
            String userId = UUID.randomUUID().toString().substring(0, 8);
            pst.setString(1, userId);
            pst.setString(2, username);
            pst.setString(3, password);
            pst.setString(4, fullName);
            pst.setString(5, email);
            pst.setString(6, phone);
            pst.setString(7, role.name());
            pst.setBoolean(8, true);
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                showMessage("Registration successful! You can now login.", 
                          new Color(0, 255, 0), Color.BLACK, "Success");
                new Login();
                setVisible(false);
            } else {
                showMessage("Registration failed. Please try again.", Color.RED, Color.WHITE, "Error");
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Database error: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    private void showMessage(String message, Color bgColor, Color textColor, String title) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        JLabel label = new JLabel(message);
        label.setForeground(textColor);
        label.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(label);
        JOptionPane.showMessageDialog(null, panel, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        new UserRegistration();
    }
}