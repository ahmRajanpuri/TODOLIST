package todolist;

// ==================== NotificationWindow.java ====================
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class NotificationWindow extends JWindow {
    private static final int WIDTH = 350;
    private static final int HEIGHT = 120;
    private static final int ANIMATION_DURATION = 300;
    private String title;
    private String description;
    private long minutesUntil;
    private Theme theme;
    
    public NotificationWindow(String title, String description, long minutesUntil, Theme theme) {
        this.title = title;
        this.description = description;
        this.minutesUntil = minutesUntil;
        this.theme = theme;
        
        setSize(WIDTH, HEIGHT);
        setAlwaysOnTop(true);
        
        // Position at bottom right
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation(screenSize.width - WIDTH - 20, screenSize.height - HEIGHT - 50);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(theme.getCardBackground());
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(theme.getAccentColor(), 2, true),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Icon and content panel
        JPanel contentPanel = new JPanel(new BorderLayout(10, 5));
        contentPanel.setOpaque(false);
        
        // Bell icon
        JLabel iconLabel = new JLabel(" ");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        
        // Text panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(theme.getTextColor());
        
        String timeText = minutesUntil == 0 ? "Starting now!" : 
                         minutesUntil == 1 ? "In 1 minute" : 
                         "In " + minutesUntil + " minutes";
        JLabel timeLabel = new JLabel(timeText);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeLabel.setForeground(theme.getAccentColor());
        
        JLabel descLabel = new JLabel(truncate(description, 40));
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(theme.getSecondaryTextColor());
        
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(timeLabel);
        if (!description.isEmpty()) {
            textPanel.add(Box.createVerticalStrut(3));
            textPanel.add(descLabel);
        }
        
        contentPanel.add(iconLabel, BorderLayout.WEST);
        contentPanel.add(textPanel, BorderLayout.CENTER);
        
        // Close button
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setForeground(theme.getSecondaryTextColor());
        closeBtn.setBackground(theme.getCardBackground());
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(30, 30));
        closeBtn.addActionListener(e -> fadeOut());
        
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeBtn.setForeground(theme.getAccentColor());
            }
            public void mouseExited(MouseEvent e) {
                closeBtn.setForeground(theme.getSecondaryTextColor());
            }
        });
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(contentPanel, BorderLayout.CENTER);
        topPanel.add(closeBtn, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.CENTER);
        add(mainPanel);
        
        // Auto-dismiss after 10 seconds
        Timer dismissTimer = new Timer(10000, e -> fadeOut());
        dismissTimer.setRepeats(false);
        dismissTimer.start();
        
        // Click to dismiss
        mainPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                fadeOut();
            }
        });
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }
    
    public void display() {
        setOpacity(0f);
        setVisible(true);
        fadeIn();
    }
    
    private void fadeIn() {
        Timer timer = new Timer(10, null);
        final float[] opacity = {0f};
        
        timer.addActionListener(e -> {
            opacity[0] += 0.05f;
            if (opacity[0] >= 1f) {
                opacity[0] = 1f;
                ((Timer)e.getSource()).stop();
            }
            setOpacity(opacity[0]);
        });
        timer.start();
    }
    
    private void fadeOut() {
        Timer timer = new Timer(10, null);
        final float[] opacity = {getOpacity()};
        
        timer.addActionListener(e -> {
            opacity[0] -= 0.05f;
            if (opacity[0] <= 0f) {
                opacity[0] = 0f;
                ((Timer)e.getSource()).stop();
                dispose();
            }
            setOpacity(opacity[0]);
        });
        timer.start();
    }
}
