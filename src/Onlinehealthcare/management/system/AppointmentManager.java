package Onlinehealthcare.management.system;

import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AppointmentManager extends JFrame implements ActionListener {
    
    JTable appointmentTable;
    JButton bRefresh, bScheduleNew, bUpdateStatus, bSendReminder, bCancel, bBack;
    JComboBox<String> statusFilter;
    JTextField searchField;
    
    AppointmentManager() {
        if (!SessionManager.getInstance().hasPermission("VIEW_ALL_APPOINTMENTS") && 
            !SessionManager.getInstance().hasPermission("SCHEDULE_APPOINTMENTS")) {
            JOptionPane.showMessageDialog(null, "Access Denied: You don't have permission to manage appointments");
            return;
        }
        
        setTitle("Appointment Management - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 1200, 700);
        panel.setBackground(new Color(109, 164, 170));
        panel.setLayout(null);
        add(panel);
        
        JLabel titleLabel = new JLabel("APPOINTMENT MANAGEMENT");
        titleLabel.setBounds(450, 10, 300, 30);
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
        
        JLabel labelStatus = new JLabel("Status:");
        labelStatus.setBounds(250, 50, 60, 25);
        labelStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
        labelStatus.setForeground(Color.WHITE);
        panel.add(labelStatus);
        
        statusFilter = new JComboBox<>();
        statusFilter.addItem("All");
        for (Appointment.AppointmentStatus status : Appointment.AppointmentStatus.values()) {
            statusFilter.addItem(status.getDisplayName());
        }
        statusFilter.setBounds(310, 50, 120, 25);
        panel.add(statusFilter);
        
        bRefresh = new JButton("Refresh");
        bRefresh.setBounds(450, 50, 80, 25);
        bRefresh.setBackground(new Color(0, 123, 255));
        bRefresh.setForeground(Color.WHITE);
        bRefresh.addActionListener(this);
        panel.add(bRefresh);
        
        appointmentTable = new JTable();
        appointmentTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        appointmentTable.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(appointmentTable);
        scrollPane.setBounds(20, 90, 1150, 450);
        panel.add(scrollPane);
        
        bScheduleNew = new JButton("Schedule New");
        bScheduleNew.setBounds(50, 570, 130, 35);
        bScheduleNew.setBackground(new Color(0, 123, 255));
        bScheduleNew.setForeground(Color.WHITE);
        bScheduleNew.addActionListener(this);
        panel.add(bScheduleNew);
        
        bUpdateStatus = new JButton("Update Status");
        bUpdateStatus.setBounds(200, 570, 130, 35);
        bUpdateStatus.setBackground(new Color(255, 165, 0));
        bUpdateStatus.setForeground(Color.WHITE);
        bUpdateStatus.addActionListener(this);
        panel.add(bUpdateStatus);
        
        bSendReminder = new JButton("Send Reminder");
        bSendReminder.setBounds(350, 570, 130, 35);
        bSendReminder.setBackground(new Color(0, 200, 0));
        bSendReminder.setForeground(Color.WHITE);
        bSendReminder.addActionListener(this);
        panel.add(bSendReminder);
        
        bCancel = new JButton("Cancel Appointment");
        bCancel.setBounds(500, 570, 150, 35);
        bCancel.setBackground(Color.RED);
        bCancel.setForeground(Color.WHITE);
        bCancel.addActionListener(this);
        panel.add(bCancel);
        
        bBack = new JButton("Back");
        bBack.setBounds(1050, 570, 100, 35);
        bBack.setBackground(Color.GRAY);
        bBack.setForeground(Color.WHITE);
        bBack.addActionListener(this);
        panel.add(bBack);
        
        loadAppointments();
        
        setSize(1220, 750);
        setLayout(null);
        setLocation(100, 50);
        setVisible(true);
    }
    
    private void loadAppointments() {
        try {
            Conn c = new Conn();
            StringBuilder query = new StringBuilder("SELECT appointment_id, patient_name, doctor_name, " +
                "DATE(appointment_datetime) as date, TIME(appointment_datetime) as time, " +
                "purpose, status, patient_email, patient_phone FROM appointments WHERE 1=1");
            
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
                query.append(" AND (patient_name LIKE '%").append(searchText).append("%' OR appointment_id LIKE '%").append(searchText).append("%')");
            }
            
            String selectedStatus = (String) statusFilter.getSelectedItem();
            if (!"All".equals(selectedStatus)) {
                for (Appointment.AppointmentStatus status : Appointment.AppointmentStatus.values()) {
                    if (status.getDisplayName().equals(selectedStatus)) {
                        query.append(" AND status = '").append(status.name()).append("'");
                        break;
                    }
                }
            }
            
            if (SessionManager.getInstance().getCurrentUserRole() == User.UserRole.DOCTOR) {
                query.append(" AND doctor_id = '").append(SessionManager.getInstance().getCurrentUserId()).append("'");
            }
            
            query.append(" ORDER BY appointment_datetime ASC");
            
            ResultSet rs = c.statement.executeQuery(query.toString());
            appointmentTable.setModel(DbUtils.resultSetToTableModel(rs));
            
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading appointments: " + e.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bRefresh) {
            loadAppointments();
        } else if (e.getSource() == bScheduleNew) {
            new AppointmentScheduler();
        } else if (e.getSource() == bUpdateStatus) {
            updateAppointmentStatus();
        } else if (e.getSource() == bSendReminder) {
            sendReminder();
        } else if (e.getSource() == bCancel) {
            cancelAppointment();
        } else if (e.getSource() == bBack) {
            setVisible(false);
        }
    }
    
    private void updateAppointmentStatus() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select an appointment to update", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        String appointmentId = appointmentTable.getValueAt(selectedRow, 0).toString();
        
        String[] statusOptions = new String[Appointment.AppointmentStatus.values().length];
        for (int i = 0; i < Appointment.AppointmentStatus.values().length; i++) {
            statusOptions[i] = Appointment.AppointmentStatus.values()[i].getDisplayName();
        }
        
        String newStatus = (String) JOptionPane.showInputDialog(
            this,
            "Select new status:",
            "Update Appointment Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statusOptions,
            statusOptions[0]
        );
        
        if (newStatus != null) {
            try {
                Conn c = new Conn();
                
                String enumName = null;
                for (Appointment.AppointmentStatus status : Appointment.AppointmentStatus.values()) {
                    if (status.getDisplayName().equals(newStatus)) {
                        enumName = status.name();
                        break;
                    }
                }
                
                String query = "UPDATE appointments SET status = ?, updated_at = NOW(), updated_by = ? WHERE appointment_id = ?";
                PreparedStatement pst = c.connection.prepareStatement(query);
                pst.setString(1, enumName);
                pst.setString(2, SessionManager.getInstance().getCurrentUserId());
                pst.setString(3, appointmentId);
                
                int result = pst.executeUpdate();
                if (result > 0) {
                    showMessage("Appointment status updated successfully", new Color(0, 255, 0), Color.BLACK, "Success");
                    loadAppointments();
                } else {
                    showMessage("Failed to update appointment status", Color.RED, Color.WHITE, "Error");
                }
                
            } catch (Exception ex) {
                ex.printStackTrace();
                showMessage("Error updating status: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
            }
        }
    }
    
    private void sendReminder() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select an appointment to send reminder", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        try {
            String appointmentId = appointmentTable.getValueAt(selectedRow, 0).toString();
            String patientName = appointmentTable.getValueAt(selectedRow, 1).toString();
            String doctorName = appointmentTable.getValueAt(selectedRow, 2).toString();
            String email = appointmentTable.getValueAt(selectedRow, 7).toString();
            String phone = appointmentTable.getValueAt(selectedRow, 8).toString();
            String purpose = appointmentTable.getValueAt(selectedRow, 5).toString();
            
            Appointment appointment = new Appointment();
            appointment.setAppointmentId(appointmentId);
            appointment.setPatientName(patientName);
            appointment.setDoctorName(doctorName);
            appointment.setPatientEmail(email);
            appointment.setPatientPhone(phone);
            appointment.setPurpose(purpose);
            
            boolean sent = NotificationService.sendAppointmentReminder(appointment);
            
            if (sent) {
                showMessage("Reminder sent successfully", new Color(0, 255, 0), Color.BLACK, "Success");
            } else {
                showMessage("Failed to send reminder", Color.RED, Color.WHITE, "Error");
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Error sending reminder: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    private void cancelAppointment() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select an appointment to cancel", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel this appointment?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String appointmentId = appointmentTable.getValueAt(selectedRow, 0).toString();
                
                Conn c = new Conn();
                String query = "UPDATE appointments SET status = 'CANCELLED', updated_at = NOW(), updated_by = ? WHERE appointment_id = ?";
                PreparedStatement pst = c.connection.prepareStatement(query);
                pst.setString(1, SessionManager.getInstance().getCurrentUserId());
                pst.setString(2, appointmentId);
                
                int result = pst.executeUpdate();
                if (result > 0) {
                    showMessage("Appointment cancelled successfully", new Color(0, 255, 0), Color.BLACK, "Success");
                    loadAppointments();
                } else {
                    showMessage("Failed to cancel appointment", Color.RED, Color.WHITE, "Error");
                }
                
            } catch (Exception ex) {
                ex.printStackTrace();
                showMessage("Error cancelling appointment: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
            }
        }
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
        new AppointmentManager();
    }
}