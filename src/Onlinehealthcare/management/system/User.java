package Onlinehealthcare.management.system;

/**
 * User class representing system users with role-based access
 */
public class User {
    private String userId;
    private String username;
    private String password;
    private UserRole role;
    private String email;
    private String phone;
    private boolean isActive;
    
    public enum UserRole {
        PATIENT("Patient"),
        DOCTOR("Doctor"), 
        ADMIN("Admin"),
        RECEPTIONIST("Receptionist");
        
        private final String displayName;
        
        UserRole(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public User() {}
    
    public User(String userId, String username, String password, UserRole role, String email, String phone) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.isActive = true;
    }
    
    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    // Permission methods
    public boolean canAccessPatientRecords() {
        return role == UserRole.DOCTOR || role == UserRole.ADMIN || role == UserRole.RECEPTIONIST;
    }
    
    public boolean canModifyPatientRecords() {
        return role == UserRole.DOCTOR || role == UserRole.ADMIN;
    }
    
    public boolean canManageUsers() {
        return role == UserRole.ADMIN;
    }
    
    public boolean canScheduleAppointments() {
        return role == UserRole.DOCTOR || role == UserRole.ADMIN || role == UserRole.RECEPTIONIST;
    }
    
    public boolean canViewAllAppointments() {
        return role == UserRole.ADMIN || role == UserRole.RECEPTIONIST;
    }
}