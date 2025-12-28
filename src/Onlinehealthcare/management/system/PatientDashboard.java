package Onlinehealthcare.management.system;

import javax.swing.*;
import java.awt.*;

public class PatientDashboard extends JFrame {

    PatientDashboard() {
        setTitle("Patient Dashboard - Healthcare Management System");
        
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

        JLabel welcomeLabel = new JLabel("Welcome, " + SessionManager.getInstance().getCurrentUser().getUsername());
        welcomeLabel.setBounds(30, 10, 400, 30);
        welcomeLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        panel1.add(welcomeLabel);

        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icon/patient.png"));
        Image image = i1.getImage().getScaledInstance(200, 200, Image.SCALE_DEFAULT);
        ImageIcon i2 = new ImageIcon(image);
        JLabel label = new JLabel(i2);
        label.setBounds(1300, 0, 200, 200);
        panel1.add(label);

        JButton btnMyAppointments = new JButton("My Appointments");
        btnMyAppointments.setBounds(30, 50, 200, 30);
        btnMyAppointments.setBackground(new Color(255, 182, 193));
        panel1.add(btnMyAppointments);
        btnMyAppointments.addActionListener(e -> JOptionPane.showMessageDialog(null, "Patient Appointment View - Coming Soon"));

        JButton btnBookAppointment = new JButton("Book Appointment");
        btnBookAppointment.setBounds(250, 50, 200, 30);
        btnBookAppointment.setBackground(new Color(255, 182, 193));
        panel1.add(btnBookAppointment);
        btnBookAppointment.addActionListener(e -> new AppointmentScheduler());

        JButton btnMyRecords = new JButton("My Medical Records");
        btnMyRecords.setBounds(30, 90, 200, 30);
        btnMyRecords.setBackground(new Color(246, 215, 118));
        panel1.add(btnMyRecords);
        btnMyRecords.addActionListener(e -> JOptionPane.showMessageDialog(null, "Patient Medical Records - Coming Soon"));

        JButton btnDepartments = new JButton("Departments");
        btnDepartments.setBounds(470, 90, 200, 30);
        btnDepartments.setBackground(new Color(173, 216, 230));
        panel1.add(btnDepartments);
        btnDepartments.addActionListener(e -> new Department());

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

        JPanel appointmentsPanel = new JPanel();
        appointmentsPanel.setBounds(50, 50, 700, 300);
        appointmentsPanel.setBackground(Color.WHITE);
        appointmentsPanel.setLayout(new BorderLayout());
        appointmentsPanel.setBorder(BorderFactory.createTitledBorder("Upcoming Appointments"));
        
        JTextArea appointmentsArea = new JTextArea();
        appointmentsArea.setEditable(false);
        appointmentsArea.setFont(new Font("Tahoma", Font.PLAIN, 12));
        appointmentsArea.setText("Your upcoming appointments will be displayed here...\n\nFeatures:\n- View scheduled appointments\n- Appointment details\n- Doctor information\n- Reschedule options");
        
        JScrollPane scrollPane = new JScrollPane(appointmentsArea);
        appointmentsPanel.add(scrollPane, BorderLayout.CENTER);
        panel.add(appointmentsPanel);

        JPanel healthPanel = new JPanel();
        healthPanel.setBounds(770, 50, 650, 300);
        healthPanel.setBackground(Color.WHITE);
        healthPanel.setLayout(new BorderLayout());
        healthPanel.setBorder(BorderFactory.createTitledBorder("Health Summary"));
        
        JTextArea healthArea = new JTextArea();
        healthArea.setEditable(false);
        healthArea.setFont(new Font("Tahoma", Font.PLAIN, 12));
        healthArea.setText("Your health summary will be displayed here...\n\nIncludes:\n- Medical history\n- Current medications\n- Recent test results\n- Health recommendations");
        
        JScrollPane healthScrollPane = new JScrollPane(healthArea);
        healthPanel.add(healthScrollPane, BorderLayout.CENTER);
        panel.add(healthPanel);

        JPanel quickActionsPanel = new JPanel();
        quickActionsPanel.setBounds(50, 370, 1370, 100);
        quickActionsPanel.setBackground(Color.WHITE);
        quickActionsPanel.setLayout(new FlowLayout());
        quickActionsPanel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        
        JButton btnEmergency = new JButton("Emergency Contact");
        btnEmergency.setBackground(Color.RED);
        btnEmergency.setForeground(Color.WHITE);
        btnEmergency.setPreferredSize(new Dimension(150, 40));
        btnEmergency.addActionListener(e -> JOptionPane.showMessageDialog(null, "Emergency: Call 911 or contact hospital directly"));
        quickActionsPanel.add(btnEmergency);
        
        JButton btnAmbulance = new JButton("Request Ambulance");
        btnAmbulance.setBackground(new Color(255, 165, 0));
        btnAmbulance.setForeground(Color.WHITE);
        btnAmbulance.setPreferredSize(new Dimension(150, 40));
        btnAmbulance.addActionListener(e -> new Ambulance());
        quickActionsPanel.add(btnAmbulance);
        
        panel.add(quickActionsPanel);

        setSize(1950, 1090);
        getContentPane().setBackground(Color.WHITE);
        setLayout(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        new PatientDashboard();
    }
}