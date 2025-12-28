package Onlinehealthcare.management.system;

import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SecurePatientRecords extends JFrame implements ActionListener {
    
    JTable patientTable;
    JTextField searchField;
    JButton bSearch, bViewDetails, bUpdateRecord, bBack;
    
    SecurePatientRecords() {
        if (!SessionManager.getInstance().hasPermission("VIEW_PATIENTS")) {
            JOptionPane.showMessageDialog(null, "Access Denied: You don't have permission to view patient records");
            return;
        }
        
        setTitle("Secure Patient Records - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 1200, 700);
        panel.setBackground(new Color(109, 164, 170));
        panel.setLayout(null);
        add(panel);
        
        JLabel titleLabel = new JLabel("SECURE PATIENT RECORDS");
        titleLabel.setBounds(450, 10, 300, 30);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);
        
        JLabel securityLabel = new JLabel("⚠️ Confidential Medical Information - Authorized Access Only");
        securityLabel.setBounds(350, 40, 500, 20);
        securityLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        securityLabel.setForeground(Color.YELLOW);
        panel.add(securityLabel);
        
        JLabel labelSearch = new JLabel("Search Patient:");
        labelSearch.setBounds(20, 80, 120, 25);
        labelSearch.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelSearch.setForeground(Color.WHITE);
        panel.add(labelSearch);
        
        searchField = new JTextField();
        searchField.setBounds(150, 80, 200, 25);
        panel.add(searchField);
        
        bSearch = new JButton("Search");
        bSearch.setBounds(360, 80, 80, 25);
        bSearch.setBackground(new Color(0, 123, 255));
        bSearch.setForeground(Color.WHITE);
        bSearch.addActionListener(this);
        panel.add(bSearch);
        
        JLabel accessLabel = new JLabel("Accessed by: " + SessionManager.getInstance().getCurrentUser().getRole().getDisplayName() + 
                                       " - " + SessionManager.getInstance().getCurrentUser().getUsername());
        accessLabel.setBounds(20, 110, 400, 20);
        accessLabel.setFont(new Font("Tahoma", Font.ITALIC, 10));
        accessLabel.setForeground(Color.LIGHT_GRAY);
        panel.add(accessLabel);
        
        patientTable = new JTable();
        patientTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        patientTable.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setBounds(20, 140, 1150, 450);
        panel.add(scrollPane);
        
        bViewDetails = new JButton("View Details");
        bViewDetails.setBounds(200, 620, 130, 35);
        bViewDetails.setBackground(new Color(0, 123, 255));
        bViewDetails.setForeground(Color.WHITE);
        bViewDetails.addActionListener(this);
        panel.add(bViewDetails);
        
        bUpdateRecord = new JButton("Update Record");
        bUpdateRecord.setBounds(350, 620, 130, 35);
        bUpdateRecord.setBackground(new Color(255, 165, 0));
        bUpdateRecord.setForeground(Color.WHITE);
        bUpdateRecord.addActionListener(this);
        bUpdateRecord.setEnabled(SessionManager.getInstance().hasPermission("MODIFY_PATIENTS"));
        panel.add(bUpdateRecord);
        
        bBack = new JButton("Back");
        bBack.setBounds(1050, 620, 100, 35);
        bBack.setBackground(Color.GRAY);
        bBack.setForeground(Color.WHITE);
        bBack.addActionListener(this);
        panel.add(bBack);
        
        loadPatientRecords("");
        
        setSize(1220, 750);
        setLayout(null);
        setLocation(100, 50);
        setVisible(true);
    }
    
    private void loadPatientRecords(String searchTerm) {
        try {
            Conn c = new Conn();
            StringBuilder query = new StringBuilder();
            
            if (SessionManager.getInstance().getCurrentUserRole() == User.UserRole.DOCTOR) {
                query.append("SELECT DISTINCT p.ID_Type, p.Number, p.Name, p.Gender, p.Disease, " +
                           "p.Room_Number, p.Time, p.Deposite " +
                           "FROM Patient_Info p " +
                           "INNER JOIN appointments a ON (p.Number = a.patient_id OR p.Name = a.patient_name) " +
                           "WHERE a.doctor_id = ?");
                
                if (!searchTerm.isEmpty()) {
                    query.append(" AND (p.Name LIKE ? OR p.Number LIKE ? OR p.Disease LIKE ?)");
                }
                
                PreparedStatement pst = c.connection.prepareStatement(query.toString());
                pst.setString(1, SessionManager.getInstance().getCurrentUserId());
                
                if (!searchTerm.isEmpty()) {
                    String searchPattern = "%" + searchTerm + "%";
                    pst.setString(2, searchPattern);
                    pst.setString(3, searchPattern);
                    pst.setString(4, searchPattern);
                }
                
                ResultSet rs = pst.executeQuery();
                patientTable.setModel(DbUtils.resultSetToTableModel(rs));
                
            } else if (SessionManager.getInstance().getCurrentUserRole() == User.UserRole.ADMIN || 
                      SessionManager.getInstance().getCurrentUserRole() == User.UserRole.RECEPTIONIST) {
                query.append("SELECT * FROM Patient_Info WHERE 1=1");
                
                if (!searchTerm.isEmpty()) {
                    query.append(" AND (Name LIKE ? OR Number LIKE ? OR Disease LIKE ?)");
                }
                
                if (!searchTerm.isEmpty()) {
                    PreparedStatement pst = c.connection.prepareStatement(query.toString());
                    String searchPattern = "%" + searchTerm + "%";
                    pst.setString(1, searchPattern);
                    pst.setString(2, searchPattern);
                    pst.setString(3, searchPattern);
                    ResultSet rs = pst.executeQuery();
                    patientTable.setModel(DbUtils.resultSetToTableModel(rs));
                } else {
                    ResultSet rs = c.statement.executeQuery(query.toString());
                    patientTable.setModel(DbUtils.resultSetToTableModel(rs));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading patient records: " + e.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bSearch) {
            String searchTerm = searchField.getText().trim();
            loadPatientRecords(searchTerm);
        } else if (e.getSource() == bViewDetails) {
            viewPatientDetails();
        } else if (e.getSource() == bUpdateRecord) {
            updatePatientRecord();
        } else if (e.getSource() == bBack) {
            setVisible(false);
        }
    }
    
    private void viewPatientDetails() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a patient to view details", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        try {
            String patientId = patientTable.getValueAt(selectedRow, 1).toString();
            String patientName = patientTable.getValueAt(selectedRow, 2).toString();
            
            JFrame detailFrame = new JFrame("Patient Details - " + patientName);
            detailFrame.setSize(600, 500);
            detailFrame.setLocationRelativeTo(this);
            
            JPanel detailPanel = new JPanel();
            detailPanel.setLayout(new BorderLayout());
            detailPanel.setBackground(Color.WHITE);
            
            JTextArea detailArea = new JTextArea();
            detailArea.setEditable(false);
            detailArea.setFont(new Font("Tahoma", Font.PLAIN, 12));
            
            StringBuilder details = new StringBuilder();
            details.append("PATIENT DETAILS\n");
            details.append("═".repeat(50)).append("\n\n");
            
            details.append("ID Type: ").append(patientTable.getValueAt(selectedRow, 0)).append("\n");
            details.append("Patient ID: ").append(patientTable.getValueAt(selectedRow, 1)).append("\n");
            details.append("Name: ").append(patientTable.getValueAt(selectedRow, 2)).append("\n");
            details.append("Gender: ").append(patientTable.getValueAt(selectedRow, 3)).append("\n");
            details.append("Disease/Condition: ").append(patientTable.getValueAt(selectedRow, 4)).append("\n");
            details.append("Room Number: ").append(patientTable.getValueAt(selectedRow, 5)).append("\n");
            details.append("Admission Time: ").append(patientTable.getValueAt(selectedRow, 6)).append("\n");
            details.append("Deposit: $").append(patientTable.getValueAt(selectedRow, 7)).append("\n\n");
            
            details.append("RECENT APPOINTMENTS\n");
            details.append("═".repeat(50)).append("\n");
            details.append("Appointment history will be loaded here...\n");
            
            detailArea.setText(details.toString());
            
            JScrollPane scrollPane = new JScrollPane(detailArea);
            detailPanel.add(scrollPane, BorderLayout.CENTER);
            
            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(ev -> detailFrame.dispose());
            detailPanel.add(closeButton, BorderLayout.SOUTH);
            
            detailFrame.add(detailPanel);
            detailFrame.setVisible(true);
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Error viewing patient details: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    private void updatePatientRecord() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a patient to update", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        if (!SessionManager.getInstance().hasPermission("MODIFY_PATIENTS")) {
            showMessage("Access Denied: You don't have permission to modify patient records", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        String patientId = patientTable.getValueAt(selectedRow, 1).toString();
        new update_patient_details();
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
        new SecurePatientRecords();
    }
}