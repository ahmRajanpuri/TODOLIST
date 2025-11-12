package todolist;

// ==================== Settings.java ====================
public class Settings {
    private int notificationMinutes;
    private String soundFile;
    private boolean notificationsEnabled;
    
    public Settings(int notificationMinutes, String soundFile, boolean notificationsEnabled) {
        this.notificationMinutes = notificationMinutes;
        this.soundFile = soundFile;
        this.notificationsEnabled = notificationsEnabled;
    }
    
    public int getNotificationMinutes() { return notificationMinutes; }
    public void setNotificationMinutes(int notificationMinutes) { this.notificationMinutes = notificationMinutes; }
    
    public String getSoundFile() { return soundFile; }
    public void setSoundFile(String soundFile) { this.soundFile = soundFile; }
    
    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
}
