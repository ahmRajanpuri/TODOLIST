package todolist;

// ==================== SettingsDialog.java ====================
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class SettingsDialog extends JDialog {
    private SettingsManager settingsManager;
    private JComboBox<String> themeCombo;
    private JCheckBox soundCheckBox;
    private JTextField soundPathField;
    private JSpinner minutesBeforeSpinner;
    private JSpinner checkIntervalSpinner;
    private boolean needsRestart = false;
    
    public SettingsDialog(JFrame parent, SettingsManager settingsManager) {
        super(parent, "Settings", true);
        this.settingsManager = settingsManager;
        
        setSize(550, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        
        Theme theme = settingsManager.getCurrentTheme();
        getContentPane().setBackground(theme.getBackgroundColor());
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(theme.getBackgroundColor());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Theme Section
        mainPanel.add(createSectionLabel("Appearance", theme));
        mainPanel.add(Box.createVerticalStrut(10));
        
        JPanel themePanel = new JPanel(new BorderLayout(10, 0));
        themePanel.setOpaque(false);
        themePanel.add(new JLabel("Theme:"), BorderLayout.WEST);
        
        String[] themes = {"Default Blue", "Dark Mode", "Nature Green", "Royal Purple", "Sunset Orange"};
        themeCombo = new JComboBox<>(themes);
        themeCombo.setSelectedItem(settingsManager.getCurrentTheme().getName());
        themeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        themePanel.add(themeCombo, BorderLayout.CENTER);
        mainPanel.add(themePanel);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Sound Section
        mainPanel.add(createSectionLabel("Notification Sound", theme));
        mainPanel.add(Box.createVerticalStrut(10));
        
        soundCheckBox = new JCheckBox("Enable notification sound");
        soundCheckBox.setSelected(settingsManager.isSoundEnabled());
        soundCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        soundCheckBox.setOpaque(false);
        soundCheckBox.setForeground(theme.getTextColor());
        mainPanel.add(soundCheckBox);
        
        mainPanel.add(Box.createVerticalStrut(10));
        
        JPanel soundPathPanel = new JPanel(new BorderLayout(10, 0));
        soundPathPanel.setOpaque(false);
        soundPathPanel.add(new JLabel("Sound file:"), BorderLayout.WEST);
        
        soundPathField = new JTextField(settingsManager.getNotificationSoundPath());
        soundPathField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JButton browseBtn = new JButton("Browse");
        browseBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        browseBtn.addActionListener(e -> browseSoundFile());
        
        JPanel soundInputPanel = new JPanel(new BorderLayout(5, 0));
        soundInputPanel.setOpaque(false);
        soundInputPanel.add(soundPathField, BorderLayout.CENTER);
        soundInputPanel.add(browseBtn, BorderLayout.EAST);
        
        soundPathPanel.add(soundInputPanel, BorderLayout.CENTER);
        mainPanel.add(soundPathPanel);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Notification Timing Section
        mainPanel.add(createSectionLabel("Notification Timing", theme));
        mainPanel.add(Box.createVerticalStrut(10));
        
        JPanel minutesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        minutesPanel.setOpaque(false);
        minutesPanel.add(new JLabel("Notify before:"));
        
        minutesBeforeSpinner = new JSpinner(new SpinnerNumberModel(
            settingsManager.getNotificationMinutesBefore(), 1, 120, 1
        ));
        minutesBeforeSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ((JSpinner.DefaultEditor) minutesBeforeSpinner.getEditor()).getTextField().setColumns(4);
        minutesPanel.add(minutesBeforeSpinner);
        minutesPanel.add(new JLabel("minutes"));
        mainPanel.add(minutesPanel);
        
        mainPanel.add(Box.createVerticalStrut(10));
        
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        intervalPanel.setOpaque(false);
        intervalPanel.add(new JLabel("Check interval:"));
        
        checkIntervalSpinner = new JSpinner(new SpinnerNumberModel(
            settingsManager.getNotificationCheckInterval(), 10, 300, 10
        ));
        checkIntervalSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ((JSpinner.DefaultEditor) checkIntervalSpinner.getEditor()).getTextField().setColumns(4);
        intervalPanel.add(checkIntervalSpinner);
        intervalPanel.add(new JLabel("seconds"));
        mainPanel.add(intervalPanel);
        
        mainPanel.add(Box.createVerticalStrut(10));
        
        JLabel infoLabel = new JLabel("<html><i>Lower check interval = more frequent checks but higher CPU usage</i></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        infoLabel.setForeground(theme.getSecondaryTextColor());
        mainPanel.add(infoLabel);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(theme.getBackgroundColor());
        
        JButton cancelBtn = createStyledButton("Cancel", theme.getSecondaryColor(), theme);
        JButton saveBtn = createStyledButton("Save Settings", theme.getAccentColor(), theme);
        
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> saveSettings());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JLabel createSectionLabel(String text, Theme theme) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(theme.getAccentColor());
        return label;
    }
    
    private JButton createStyledButton(String text, Color color, Theme theme) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 40));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }
    
    private void browseSoundFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".wav");
            }
            public String getDescription() {
                return "WAV Audio Files (*.wav)";
            }
        });
        
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            soundPathField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void saveSettings() {
        String oldTheme = settingsManager.getCurrentTheme().getName();
        String newTheme = (String) themeCombo.getSelectedItem();
        
        settingsManager.setTheme(newTheme);
        settingsManager.setSoundEnabled(soundCheckBox.isSelected());
        settingsManager.setNotificationSoundPath(soundPathField.getText());
        settingsManager.setNotificationMinutesBefore((int) minutesBeforeSpinner.getValue());
        settingsManager.setNotificationCheckInterval((int) checkIntervalSpinner.getValue());
        
        if (!oldTheme.equals(newTheme)) {
            needsRestart = true;
        }
        
        // JOptionPane.showMessageDialog(
        //     this,
        //     needsRestart ? "Settings saved! Please restart the application for theme changes." 
        //                 : "Settings saved successfully!",
        //     "Success",
        //     JOptionPane.INFORMATION_MESSAGE
        // );
        
        dispose();
    }
    
    public boolean needsRestart() {
        return needsRestart;
    }
}
