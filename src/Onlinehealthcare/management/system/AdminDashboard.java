package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    AdminDashboard() {
        setTitle("Admin Dashboard - Healthcare Management System");
        
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(5, 160, 1525, 670);
        panel.setBackground(new Color(109, 164, 170));
        add(panel);

        JPanel panel1 = new JPanel();
        panel1.setLayout(null);
        panel1.setBounds(5, 5, 1525, 150);
        panel1.setBackground(new Color(109, 164, 170));
        add(panel1);

        JLabel welcomeLabel = new JLabel("Welcome, Admin " + SessionManager.getInstance().getCurrentUser().getUsername());
        welcomeLabel.setBounds(30, 10, 400, 30);
        welcomeLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        panel1.add(welcomeLabel);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icon/dr.png"));
        Image image = i1.getImage().getScaledInstance(250, 250, Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(image);
        JLabel label = new JLabel(i2);
        label.setBounds(1300, 0, 250, 250);
        panel1.add(label);

        JButton btnUserManagement = new JButton("User Management");
        btnUserManagement.setBounds(30, 50, 200, 30);
        btnUserManagement.setBackground(new Color(246, 215, 118));
        panel1.add(btnUserManagement);
        btnUserManagement.addActionListener(e -> new UserManagement());

        JButton btnPatients = new JButton("All Patients");
        btnPatients.setBounds(30, 90, 200, 30);
        btnPatients.setBackground(new Color(246, 215, 118));
        panel1.add(btnPatients);
        btnPatients.addActionListener(e -> new ALL_Patient_Info());

        JButton btnNewPatient = new JButton("Add New Patient");
        btnNewPatient.setBounds(250, 90, 200, 30);
        btnNewPatient.setBackground(new Color(246, 215, 118));
        panel1.add(btnNewPatient);
        btnNewPatient.addActionListener(e -> new NEW_PATIENT());

        JButton btnAppointments = new JButton("Manage Appointments");
        btnAppointments.setBounds(470, 50, 200, 30);
        btnAppointments.setBackground(new Color(255, 182, 193));
        panel1.add(btnAppointments);
        btnAppointments.addActionListener(e -> new AppointmentManager());

        JButton btnScheduleAppointment = new JButton("Schedule Appointment");
        btnScheduleAppointment.setBounds(470, 90, 200, 30);
        btnScheduleAppointment.setBackground(new Color(255, 182, 193));
        panel1.add(btnScheduleAppointment);
        btnScheduleAppointment.addActionListener(e -> new AppointmentScheduler());

        JButton btnRooms = new JButton("Room Management");
        btnRooms.setBounds(690, 50, 200, 30);
        btnRooms.setBackground(new Color(173, 216, 230));
        panel1.add(btnRooms);
        btnRooms.addActionListener(e -> new Room());

        JButton btnDepartments = new JButton("Departments");
        btnDepartments.setBounds(690, 90, 200, 30);
        btnDepartments.setBackground(new Color(173, 216, 230));
        panel1.add(btnDepartments);
        btnDepartments.addActionListener(e -> new Department());

        JButton btnEmployees = new JButton("Employee Info");
        btnEmployees.setBounds(910, 50, 200, 30);
        btnEmployees.setBackground(new Color(144, 238, 144));
        panel1.add(btnEmployees);
        btnEmployees.addActionListener(e -> new Employee_info());

        JButton btnAmbulance = new JButton("Ambulance Management");
        btnAmbulance.setBounds(910, 90, 200, 30);
        btnAmbulance.setBackground(new Color(144, 238, 144));
        panel1.add(btnAmbulance);
        btnAmbulance.addActionListener(e -> new Ambulance());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(1130, 90, 150, 30);
        btnLogout.setBackground(Color.RED);
        btnLogout.setForeground(Color.WHITE);
        panel1.add(btnLogout);
        btnLogout.addActionListener(e -> {
            SessionManager.getInstance().logout();
            setVisible(false);
            new Login();
        });

        JPanel statsPanel = new JPanel();
        statsPanel.setBounds(50, 50, 1400, 200);
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setLayout(new GridLayout(2, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("System Statistics"));
        
        statsPanel.add(createStatCard("Total Users", "0", Color.BLUE));
        statsPanel.add(createStatCard("Active Patients", "0", Color.GREEN));
        statsPanel.add(createStatCard("Today's Appointments", "0", Color.ORANGE));
        statsPanel.add(createStatCard("Available Rooms", "0", Color.CYAN));
        statsPanel.add(createStatCard("Total Doctors", "0", Color.MAGENTA));
        statsPanel.add(createStatCard("Pending Appointments", "0", Color.RED));
        statsPanel.add(createStatCard("Discharged Today", "0", Color.GRAY));
        statsPanel.add(createStatCard("System Uptime", "99.9%", Color.DARK_GRAY));
        
        panel.add(statsPanel);

        setSize(1950, 1090);
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);
        setVisible(true);
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createRaisedBevelBorder());
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Tahoma", Font.BOLD, 18));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }

    public static void main(String[] args) {
        new AdminDashboard();
    }
}