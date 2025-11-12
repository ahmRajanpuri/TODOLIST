package todolist;

// ==================== SettingsManager.java ====================
import java.io.*;
import java.util.Properties;

public class SettingsManager {
    private static final String SETTINGS_FILE = "todo_settings.properties";
    private Properties properties;
    private Theme currentTheme;
    
    public SettingsManager() {
        properties = new Properties();
        loadSettings();
    }
    
    private void loadSettings() {
        try {
            File file = new File(SETTINGS_FILE);
            if (file.exists()) {
                properties.load(new FileInputStream(file));
            } else {
                setDefaultSettings();
            }
            loadTheme();
        } catch (IOException e) {
            setDefaultSettings();
        }
    }
    
    private void setDefaultSettings() {
        properties.setProperty("theme", "Default Blue");
        properties.setProperty("soundEnabled", "true");
        properties.setProperty("soundPath", "notification.wav");
        properties.setProperty("notificationMinutesBefore", "15");
        properties.setProperty("notificationCheckInterval", "60");
        saveSettings();
    }
    
    public void saveSettings() {
        try {
            properties.store(new FileOutputStream(SETTINGS_FILE), "TODO App Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTheme() {
        String themeName = properties.getProperty("theme", "Default Blue");
        switch (themeName) {
            case "Dark Mode": currentTheme = Theme.getDarkTheme(); break;
            case "Nature Green": currentTheme = Theme.getGreenTheme(); break;
            case "Royal Purple": currentTheme = Theme.getPurpleTheme(); break;
            case "Sunset Orange": currentTheme = Theme.getOrangeTheme(); break;
            default: currentTheme = Theme.getDefaultTheme();
        }
    }
    
    // Getters
    public Theme getCurrentTheme() { return currentTheme; }
    
    public boolean isSoundEnabled() {
        return Boolean.parseBoolean(properties.getProperty("soundEnabled", "true"));
    }
    
    public String getNotificationSoundPath() {
        return properties.getProperty("soundPath", "notification.wav");
    }
    
    public int getNotificationMinutesBefore() {
        return Integer.parseInt(properties.getProperty("notificationMinutesBefore", "15"));
    }
    
    public int getNotificationCheckInterval() {
        return Integer.parseInt(properties.getProperty("notificationCheckInterval", "60"));
    }
    
    // Setters
    public void setTheme(String themeName) {
        properties.setProperty("theme", themeName);
        loadTheme();
        saveSettings();
    }
    
    public void setSoundEnabled(boolean enabled) {
        properties.setProperty("soundEnabled", String.valueOf(enabled));
        saveSettings();
    }
    
    public void setNotificationSoundPath(String path) {
        properties.setProperty("soundPath", path);
        saveSettings();
    }
    
    public void setNotificationMinutesBefore(int minutes) {
        properties.setProperty("notificationMinutesBefore", String.valueOf(minutes));
        saveSettings();
    }
    
    public void setNotificationCheckInterval(int seconds) {
        properties.setProperty("notificationCheckInterval", String.valueOf(seconds));
        saveSettings();
    }
}
