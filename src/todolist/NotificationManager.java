package todolist;

// ==================== NotificationManager.java ====================
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.Timer;
import javax.sound.sampled.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class NotificationManager {
    private Timer timer;
    private DatabaseManager dbManager;
    private SettingsManager settingsManager;
    private Set<Integer> notifiedTodos;
    private JFrame parentFrame;
    
    public NotificationManager(DatabaseManager dbManager, SettingsManager settingsManager, JFrame parentFrame) {
        this.dbManager = dbManager;
        this.settingsManager = settingsManager;
        this.parentFrame = parentFrame;
        this.notifiedTodos = new HashSet<>();
        startNotificationChecker();
    }
    
    private void startNotificationChecker() {
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkUpcomingTodos();
            }
        }, 0, settingsManager.getNotificationCheckInterval() * 1000);
    }
    
    private void checkUpcomingTodos() {
        try {
            ResultSet rs = dbManager.getAllTodos();
            LocalDateTime now = LocalDateTime.now();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                boolean completed = rs.getBoolean("completed");
                Timestamp scheduledTime = rs.getTimestamp("scheduled_time");
                
                if (!completed && !notifiedTodos.contains(id)) {
                    LocalDateTime todoTime = scheduledTime.toLocalDateTime();
                    long minutesUntil = ChronoUnit.MINUTES.between(now, todoTime);
                    
                    int notifyBefore = settingsManager.getNotificationMinutesBefore();
                    
                    if (minutesUntil <= notifyBefore && minutesUntil >= 0) {
                        String title = rs.getString("title");
                        String description = rs.getString("description");
                        showNotification(title, description, minutesUntil);
                        notifiedTodos.add(id);
                        playNotificationSound();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showNotification(String title, String description, long minutesUntil) {
        SwingUtilities.invokeLater(() -> {
            NotificationWindow notification = new NotificationWindow(
                title, 
                description != null ? description : "", 
                minutesUntil,
                settingsManager.getCurrentTheme()
            );
            notification.display();
        });
    }
    
    private void playNotificationSound() {
        if (!settingsManager.isSoundEnabled()) return;
        
        new Thread(() -> {
            try {
                String soundPath = settingsManager.getNotificationSoundPath();
                File soundFile = new File(soundPath);
                
                if (!soundFile.exists()) {
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }
                
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } catch (Exception e) {
                Toolkit.getDefaultToolkit().beep();
            }
        }).start();
    }
    
    public void resetNotifications() {
        notifiedTodos.clear();
    }
    
    public void restartTimer() {
        if (timer != null) {
            timer.cancel();
        }
        startNotificationChecker();
    }
    
    public void stop() {
        if (timer != null) {
            timer.cancel();
        }
    }
}
