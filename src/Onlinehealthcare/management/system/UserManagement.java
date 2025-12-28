package Onlinehealthcare.management.system;

import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;

public class UserManagement extends JFrame implements ActionListener {
    
    JTable userTable;
    JButton bRefresh, bAddUser, bEditUser, bDeactivateUser, bResetPassword, bBack;
    JTextField searchField;
    JComboBox<String> roleFilter;
    
    UserManagement() {
        if (!SessionManager.getInstance().hasPermission("MANAGE_USERS")) {
            JOptionPane.showMessageDialog(null, "Access Denied: You don't have permission to manage users");
            return;
        }
        
        setTitle("User Management - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 1200, 700);
        panel.setBackground(new Color(109, 164, 170));
        panel.setLayout(null);
        add(panel);
        
        JLabel titleLabel = new JLabel("USER MANAGEMENT");
        titleLabel.setBounds(500, 10, 200, 30);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);
        
        JLabel labelSearch = new JLabel("Search:");
        labelSearch.setBounds(20, 50, 60, 25);
        labelSearch.setFont(new Font("Tahoma", Font.BOLD, 12));
        labelSearch.setForeground(Color.WHITE);
        panel.add(labelSearch);
        
        searchField = new JTextField();
        searchField.setBounds(80, 50, 150, 25);
        panel.add(searchField);
        
        JLabel labelRole = new JLabel("Role:");
        labelRole.setBounds(250, 50, 60, 25);
        labelRole.setFont(new Font("Tahoma", Font.BOLD, 12));
        labelRole.setForeground(Color.WHITE);
        panel.add(labelRole);
        
        roleFilter = new JComboBox<>();
        roleFilter.addItem("All Roles");
        for (User.UserRole role : User.UserRole.values()) {
            roleFilter.addItem(role.getDisplayName());
        }
        roleFilter.setBounds(310, 50, 120, 25);
        panel.add(roleFilter);
        
        bRefresh = new JButton("Refresh");
        bRefresh.setBounds(450, 50, 80, 25);
        bRefresh.setBackground(new Color(0, 123, 255));
        bRefresh.setForeground(Color.WHITE);
        bRefresh.addActionListener(this);
        panel.add(bRefresh);
        
        userTable = new JTable();
        userTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        userTable.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBounds(20, 90, 1150, 450);
        panel.add(scrollPane);
        
        bAddUser = new JButton("Add User");
        bAddUser.setBounds(50, 570, 120, 35);
        bAddUser.setBackground(new Color(0, 123, 255));
        bAddUser.setForeground(Color.WHITE);
        bAddUser.addActionListener(this);
        panel.add(bAddUser);
        
        bEditUser = new JButton("Edit User");
        bEditUser.setBounds(190, 570, 120, 35);
        bEditUser.setBackground(new Color(255, 165, 0));
        bEditUser.setForeground(Color.WHITE);
        bEditUser.addActionListener(this);
        panel.add(bEditUser);
        
        bResetPassword = new JButton("Reset Password");
        bResetPassword.setBounds(330, 570, 140, 35);
        bResetPassword.setBackground(new Color(255, 193, 7));
        bResetPassword.setForeground(Color.BLACK);
        bResetPassword.addActionListener(this);
        panel.add(bResetPassword);
        
        bDeactivateUser = new JButton("Toggle Status");
        bDeactivateUser.setBounds(490, 570, 130, 35);
        bDeactivateUser.setBackground(Color.RED);
        bDeactivateUser.setForeground(Color.WHITE);
        bDeactivateUser.addActionListener(this);
        panel.add(bDeactivateUser);
        
        bBack = new JButton("Back");
        bBack.setBounds(1050, 570, 100, 35);
        bBack.setBackground(Color.GRAY);
        bBack.setForeground(Color.WHITE);
        bBack.addActionListener(this);
        panel.add(bBack);
        
        loadUsers();
        
        setSize(1220, 750);
        setLayout(null);
        setLocation(100, 50);
        setVisible(true);
    }
    
    private void loadUsers() {
        try {
            Conn c = new Conn();
            StringBuilder query = new StringBuilder("SELECT user_id, username, full_name, email, phone, role, is_active, created_at FROM users WHERE 1=1");
            
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
                query.append(" AND (username LIKE '%").append(searchText).append("%' OR full_name LIKE '%").append(searchText).append("%' OR email LIKE '%").append(searchText).append("%')");
            }
            
            String selectedRole = (String) roleFilter.getSelectedItem();
            if (!"All Roles".equals(selectedRole)) {
                for (User.UserRole role : User.UserRole.values()) {
                    if (role.getDisplayName().equals(selectedRole)) {
                        query.append(" AND role = '").append(role.name()).append("'");
                        break;
                    }
                }
            }
            
            query.append(" ORDER BY created_at DESC");
            
            ResultSet rs = c.statement.executeQuery(query.toString());
            userTable.setModel(DbUtils.resultSetToTableModel(rs));
            
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading users: " + e.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bRefresh) {
            loadUsers();
        } else if (e.getSource() == bAddUser) {
            new UserRegistration();
        } else if (e.getSource() == bEditUser) {
            editUser();
        } else if (e.getSource() == bResetPassword) {
            resetPassword();
        } else if (e.getSource() == bDeactivateUser) {
            toggleUserStatus();
        } else if (e.getSource() == bBack) {
            setVisible(false);
        }
    }
    
    private void editUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a user to edit", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        showMessage("Edit User functionality - Coming Soon", new Color(0, 255, 0), Color.BLACK, "Info");
    }
    
    private void resetPassword() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a user to reset password", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        showMessage("Reset Password functionality - Coming Soon", new Color(0, 255, 0), Color.BLACK, "Info");
    }
    
    private void toggleUserStatus() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a user to toggle status", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        showMessage("Toggle User Status functionality - Coming Soon", new Color(0, 255, 0), Color.BLACK, "Info");
    }
    
    private void showMessage(String message, Color bgColor, Color textColor, String title) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        JLabel label = new JLabel(message);
        label.setForeground(textColor);
        label.setFont(new Font("Tahoma", Font.BOLD, 12));
        panel.add(label);
        JOptionPane.showMessageDialog(null, panel, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        new UserManagement();
    }
}