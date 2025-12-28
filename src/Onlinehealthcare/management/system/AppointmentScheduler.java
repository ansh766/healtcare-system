package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class AppointmentScheduler extends JFrame implements ActionListener {
    
    JTextField textPatientId, textPatientName, textPatientEmail, textPatientPhone, textPurpose;
    JComboBox<String> doctorComboBox, timeSlotComboBox;
    JSpinner dateSpinner;
    JButton bSchedule, bCancel, bBack;
    
    AppointmentScheduler() {
        if (!SessionManager.getInstance().hasPermission("SCHEDULE_APPOINTMENTS")) {
            JOptionPane.showMessageDialog(null, "Access Denied: You don't have permission to schedule appointments");
            return;
        }
        
        setTitle("Schedule Appointment - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 600, 550);
        panel.setBackground(new Color(109, 164, 170));
        panel.setLayout(null);
        add(panel);
        
        JLabel titleLabel = new JLabel("SCHEDULE APPOINTMENT");
        titleLabel.setBounds(180, 20, 250, 30);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);
        
        JLabel labelPatientId = new JLabel("Patient ID:");
        labelPatientId.setBounds(30, 70, 120, 25);
        labelPatientId.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPatientId.setForeground(Color.WHITE);
        panel.add(labelPatientId);
        
        textPatientId = new JTextField();
        textPatientId.setBounds(160, 70, 150, 25);
        panel.add(textPatientId);
        
        JButton bSearchPatient = new JButton("Search");
        bSearchPatient.setBounds(320, 70, 80, 25);
        bSearchPatient.setBackground(new Color(0, 123, 255));
        bSearchPatient.setForeground(Color.WHITE);
        panel.add(bSearchPatient);
        bSearchPatient.addActionListener(e -> searchPatient());
        
        JLabel labelPatientName = new JLabel("Patient Name:");
        labelPatientName.setBounds(30, 110, 120, 25);
        labelPatientName.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPatientName.setForeground(Color.WHITE);
        panel.add(labelPatientName);
        
        textPatientName = new JTextField();
        textPatientName.setBounds(160, 110, 200, 25);
        textPatientName.setEditable(false);
        panel.add(textPatientName);
        
        JLabel labelPatientEmail = new JLabel("Patient Email:");
        labelPatientEmail.setBounds(30, 150, 120, 25);
        labelPatientEmail.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPatientEmail.setForeground(Color.WHITE);
        panel.add(labelPatientEmail);
        
        textPatientEmail = new JTextField();
        textPatientEmail.setBounds(160, 150, 200, 25);
        panel.add(textPatientEmail);
        
        JLabel labelPatientPhone = new JLabel("Patient Phone:");
        labelPatientPhone.setBounds(30, 190, 120, 25);
        labelPatientPhone.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPatientPhone.setForeground(Color.WHITE);
        panel.add(labelPatientPhone);
        
        textPatientPhone = new JTextField();
        textPatientPhone.setBounds(160, 190, 200, 25);
        panel.add(textPatientPhone);
        
        JLabel labelDoctor = new JLabel("Doctor:");
        labelDoctor.setBounds(30, 230, 120, 25);
        labelDoctor.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelDoctor.setForeground(Color.WHITE);
        panel.add(labelDoctor);
        
        doctorComboBox = new JComboBox<>();
        doctorComboBox.setBounds(160, 230, 200, 25);
        loadDoctors();
        panel.add(doctorComboBox);
        
        JLabel labelDate = new JLabel("Date:");
        labelDate.setBounds(30, 270, 120, 25);
        labelDate.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelDate.setForeground(Color.WHITE);
        panel.add(labelDate);
        
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setBounds(160, 270, 200, 25);
        panel.add(dateSpinner);
        
        JLabel labelTime = new JLabel("Time Slot:");
        labelTime.setBounds(30, 310, 120, 25);
        labelTime.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelTime.setForeground(Color.WHITE);
        panel.add(labelTime);
        
        timeSlotComboBox = new JComboBox<>();
        loadTimeSlots();
        timeSlotComboBox.setBounds(160, 310, 200, 25);
        panel.add(timeSlotComboBox);
        
        JLabel labelPurpose = new JLabel("Purpose:");
        labelPurpose.setBounds(30, 350, 120, 25);
        labelPurpose.setFont(new Font("Tahoma", Font.BOLD, 14));
        labelPurpose.setForeground(Color.WHITE);
        panel.add(labelPurpose);
        
        textPurpose = new JTextField();
        textPurpose.setBounds(160, 350, 300, 25);
        panel.add(textPurpose);
        
        bSchedule = new JButton("Schedule Appointment");
        bSchedule.setBounds(100, 420, 180, 35);
        bSchedule.setBackground(new Color(0, 123, 255));
        bSchedule.setForeground(Color.WHITE);
        bSchedule.addActionListener(this);
        panel.add(bSchedule);
        
        bBack = new JButton("Back");
        bBack.setBounds(300, 420, 100, 35);
        bBack.setBackground(Color.GRAY);
        bBack.setForeground(Color.WHITE);
        bBack.addActionListener(this);
        panel.add(bBack);
        
        bCancel = new JButton("Cancel");
        bCancel.setBounds(420, 420, 100, 35);
        bCancel.setBackground(Color.RED);
        bCancel.setForeground(Color.WHITE);
        bCancel.addActionListener(this);
        panel.add(bCancel);
        
        setSize(620, 600);
        setLayout(null);
        setLocation(300, 150);
        setVisible(true);
    }
    
    private void loadDoctors() {
        try {
            Conn c = new Conn();
            String query = "SELECT user_id, full_name FROM users WHERE role = 'DOCTOR' AND is_active = 1";
            ResultSet rs = c.statement.executeQuery(query);
            
            while (rs.next()) {
                String doctorInfo = rs.getString("user_id") + " - Dr. " + rs.getString("full_name");
                doctorComboBox.addItem(doctorInfo);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadTimeSlots() {
        String[] timeSlots = {
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00"
        };
        
        for (String slot : timeSlots) {
            timeSlotComboBox.addItem(slot);
        }
    }
    
    private void searchPatient() {
        String patientId = textPatientId.getText().trim();
        if (patientId.isEmpty()) {
            showMessage("Please enter Patient ID", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        try {
            Conn c = new Conn();
            String query = "SELECT * FROM Patient_Info WHERE Number = ?";
            PreparedStatement pst = c.connection.prepareStatement(query);
            pst.setString(1, patientId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                textPatientName.setText(rs.getString("Name"));
                String userQuery = "SELECT email, phone FROM users WHERE username = ?";
                PreparedStatement userPst = c.connection.prepareStatement(userQuery);
                userPst.setString(1, rs.getString("Name"));
                ResultSet userRs = userPst.executeQuery();
                
                if (userRs.next()) {
                    textPatientEmail.setText(userRs.getString("email"));
                    textPatientPhone.setText(userRs.getString("phone"));
                }
            } else {
                showMessage("Patient not found", Color.RED, Color.WHITE, "Error");
                textPatientName.setText("");
                textPatientEmail.setText("");
                textPatientPhone.setText("");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error searching patient", Color.RED, Color.WHITE, "Error");
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == bSchedule) {
            scheduleAppointment();
        } else if (e.getSource() == bBack) {
            setVisible(false);
        } else if (e.getSource() == bCancel) {
            setVisible(false);
        }
    }
    
    private void scheduleAppointment() {
        if (textPatientId.getText().trim().isEmpty() || textPatientName.getText().trim().isEmpty() ||
            textPatientEmail.getText().trim().isEmpty() || textPatientPhone.getText().trim().isEmpty() ||
            textPurpose.getText().trim().isEmpty()) {
            showMessage("Please fill all required fields", Color.RED, Color.WHITE, "Error");
            return;
        }
        
        try {
            Conn c = new Conn();
            
            String selectedDoctor = (String) doctorComboBox.getSelectedItem();
            String doctorId = selectedDoctor.split(" - ")[0];
            String doctorName = selectedDoctor.split(" - Dr. ")[1];
            
            java.util.Date selectedDate = (java.util.Date) dateSpinner.getValue();
            String selectedTime = (String) timeSlotComboBox.getSelectedItem();
            
            LocalDateTime appointmentDateTime = LocalDateTime.parse(
                new java.text.SimpleDateFormat("yyyy-MM-dd").format(selectedDate) + " " + selectedTime,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
            
            String checkQuery = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_datetime = ? AND status != 'CANCELLED'";
            PreparedStatement checkStmt = c.connection.prepareStatement(checkQuery);
            checkStmt.setString(1, doctorId);
            checkStmt.setString(2, appointmentDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            ResultSet checkRs = checkStmt.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                showMessage("Time slot already booked. Please select another time.", Color.RED, Color.WHITE, "Error");
                return;
            }
            
            String appointmentId = "APT" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String insertQuery = "INSERT INTO appointments (appointment_id, patient_id, patient_name, doctor_id, doctor_name, appointment_datetime, purpose, status, patient_email, patient_phone, created_at, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?)";
            
            PreparedStatement pst = c.connection.prepareStatement(insertQuery);
            pst.setString(1, appointmentId);
            pst.setString(2, textPatientId.getText().trim());
            pst.setString(3, textPatientName.getText().trim());
            pst.setString(4, doctorId);
            pst.setString(5, doctorName);
            pst.setString(6, appointmentDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pst.setString(7, textPurpose.getText().trim());
            pst.setString(8, Appointment.AppointmentStatus.SCHEDULED.name());
            pst.setString(9, textPatientEmail.getText().trim());
            pst.setString(10, textPatientPhone.getText().trim());
            pst.setString(11, SessionManager.getInstance().getCurrentUserId());
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                Appointment appointment = new Appointment(
                    appointmentId,
                    textPatientId.getText().trim(),
                    textPatientName.getText().trim(),
                    doctorId,
                    doctorName,
                    appointmentDateTime,
                    textPurpose.getText().trim(),
                    textPatientEmail.getText().trim(),
                    textPatientPhone.getText().trim()
                );
                
                NotificationService.sendAppointmentConfirmation(appointment);
                
                showMessage("Appointment scheduled successfully!\nAppointment ID: " + appointmentId, 
                          new Color(0, 255, 0), Color.BLACK, "Success");
                
                clearForm();
            } else {
                showMessage("Failed to schedule appointment", Color.RED, Color.WHITE, "Error");
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("Error scheduling appointment: " + ex.getMessage(), Color.RED, Color.WHITE, "Error");
        }
    }
    
    private void clearForm() {
        textPatientId.setText("");
        textPatientName.setText("");
        textPatientEmail.setText("");
        textPatientPhone.setText("");
        textPurpose.setText("");
        doctorComboBox.setSelectedIndex(0);
        timeSlotComboBox.setSelectedIndex(0);
    }
    
    private void showMessage(String message, Color bgColor, Color textColor, String title) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        JLabel label = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        label.setForeground(textColor);
        label.setFont(new Font("Tahoma", Font.BOLD, 12));
        panel.add(label);
        JOptionPane.showMessageDialog(null, panel, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        new AppointmentScheduler();
    }
}