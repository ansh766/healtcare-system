package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;

public class DoctorDashboard extends JFrame {

    DoctorDashboard() {
        setTitle("Doctor Dashboard - Healthcare Management System");
        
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

        JLabel welcomeLabel = new JLabel("Welcome, Dr. " + SessionManager.getInstance().getCurrentUser().getUsername());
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

        JButton btnMyAppointments = new JButton("My Appointments");
        btnMyAppointments.setBounds(30, 50, 200, 30);
        btnMyAppointments.setBackground(new Color(255, 182, 193));
        panel1.add(btnMyAppointments);
        btnMyAppointments.addActionListener(e -> new AppointmentManager());

        JButton btnScheduleAppointment = new JButton("Schedule Appointment");
        btnScheduleAppointment.setBounds(250, 50, 200, 30);
        btnScheduleAppointment.setBackground(new Color(255, 182, 193));
        panel1.add(btnScheduleAppointment);
        btnScheduleAppointment.addActionListener(e -> new AppointmentScheduler());

        JButton btnMyPatients = new JButton("My Patients");
        btnMyPatients.setBounds(30, 90, 200, 30);
        btnMyPatients.setBackground(new Color(246, 215, 118));
        panel1.add(btnMyPatients);
        btnMyPatients.addActionListener(e -> new SecurePatientRecords());

        JButton btnPatientRecords = new JButton("Patient Records");
        btnPatientRecords.setBounds(250, 90, 200, 30);
        btnPatientRecords.setBackground(new Color(246, 215, 118));
        panel1.add(btnPatientRecords);
        btnPatientRecords.addActionListener(e -> new SecurePatientRecords());

        JButton btnDepartments = new JButton("Departments");
        btnDepartments.setBounds(470, 50, 200, 30);
        btnDepartments.setBackground(new Color(144, 238, 144));
        panel1.add(btnDepartments);
        btnDepartments.addActionListener(e -> new Department());

        JButton btnRoomStatus = new JButton("Room Status");
        btnRoomStatus.setBounds(470, 90, 200, 30);
        btnRoomStatus.setBackground(new Color(144, 238, 144));
        panel1.add(btnRoomStatus);
        btnRoomStatus.addActionListener(e -> new SearchRoom());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(690, 90, 150, 30);
        btnLogout.setBackground(Color.RED);
        btnLogout.setForeground(Color.WHITE);
        panel1.add(btnLogout);
        btnLogout.addActionListener(e -> {
            SessionManager.getInstance().logout();
            setVisible(false);
            new Login();
        });

        JPanel schedulePanel = new JPanel();
        schedulePanel.setBounds(50, 50, 700, 300);
        schedulePanel.setBackground(Color.WHITE);
        schedulePanel.setLayout(new BorderLayout());
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Today's Schedule"));
        
        JTextArea scheduleArea = new JTextArea();
        scheduleArea.setEditable(false);
        scheduleArea.setFont(new Font("Tahoma", Font.PLAIN, 12));
        scheduleArea.setText("Today's appointments will be loaded here...\n\nFeatures:\n- View today's appointments\n- Patient information\n- Appointment status\n- Quick actions");
        
        JScrollPane scrollPane = new JScrollPane(scheduleArea);
        schedulePanel.add(scrollPane, BorderLayout.CENTER);
        panel.add(schedulePanel);

        JPanel statsPanel = new JPanel();
        statsPanel.setBounds(770, 50, 650, 300);
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setLayout(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Quick Statistics"));
        
        statsPanel.add(createStatCard("Today's Appointments", "0", Color.BLUE));
        statsPanel.add(createStatCard("Pending Appointments", "0", Color.ORANGE));
        statsPanel.add(createStatCard("Completed Today", "0", Color.GREEN));
        statsPanel.add(createStatCard("Total Patients", "0", Color.CYAN));
        statsPanel.add(createStatCard("This Week", "0", Color.MAGENTA));
        statsPanel.add(createStatCard("Next Appointment", "None", Color.GRAY));
        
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
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 10));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }

    public static void main(String[] args) {
        new DoctorDashboard();
    }
}