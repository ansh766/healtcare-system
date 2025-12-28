package Onlinehealthcare.management.system;

/**
 * Session Manager to handle user authentication and session state
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private boolean isLoggedIn;
    
    private SessionManager() {
        this.isLoggedIn = false;
    }
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void login(User user) {
        this.currentUser = user;
        this.isLoggedIn = true;
    }
    
    public void logout() {
        this.currentUser = null;
        this.isLoggedIn = false;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn && currentUser != null;
    }
    
    public boolean hasPermission(String permission) {
        if (!isLoggedIn()) return false;
        
        switch (permission) {
            case "VIEW_PATIENTS":
                return currentUser.canAccessPatientRecords();
            case "MODIFY_PATIENTS":
                return currentUser.canModifyPatientRecords();
            case "MANAGE_USERS":
                return currentUser.canManageUsers();
            case "SCHEDULE_APPOINTMENTS":
                return currentUser.canScheduleAppointments();
            case "VIEW_ALL_APPOINTMENTS":
                return currentUser.canViewAllAppointments();
            default:
                return false;
        }
    }
    
    public String getCurrentUserId() {
        return isLoggedIn() ? currentUser.getUserId() : null;
    }
    
    public User.UserRole getCurrentUserRole() {
        return isLoggedIn() ? currentUser.getRole() : null;
    }
}