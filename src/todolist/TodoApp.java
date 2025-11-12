package todolist;

// ==================== TodoApp.java (Main Application) ====================
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.net.URL;

public class TodoApp extends JFrame {
    private DatabaseManager dbManager;
    private JPanel todoListPanel;
    private JScrollPane scrollPane;
    private JLabel emptyLabel;
    private SettingsManager settingsManager;
    private NotificationManager notificationManager;
    private JPanel header;
    private JPanel mainContainer;
    private JLabel statusLabel; // New status label

    public TodoApp() {
        dbManager = new DatabaseManager();

        // Initialize settings and notification manager
        settingsManager = new SettingsManager();
        notificationManager = new NotificationManager(dbManager, settingsManager, this);

        setTitle("Modern TODO List");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
    URL iconURL = getClass().getResource("/images/logo.png");
    if (iconURL != null) {
        setIconImage(new ImageIcon(iconURL).getImage());
    } else {
        System.err.println("Icon file not found in resources!");
    }
} catch (Exception e) {
    System.err.println("Could not load icon: " + e.getMessage());
}


        // Main container
        mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(settingsManager.getCurrentTheme().getBackgroundColor());

        // Header
        header = createHeader();
        mainContainer.add(header, BorderLayout.NORTH);

        // Todo list container
        todoListPanel = new JPanel();
        todoListPanel.setLayout(new BoxLayout(todoListPanel, BoxLayout.Y_AXIS));
        todoListPanel.setBackground(settingsManager.getCurrentTheme().getBackgroundColor());
        todoListPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        scrollPane = new JScrollPane(todoListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(settingsManager.getCurrentTheme().getBackgroundColor());

        emptyLabel = new JLabel("No todos yet. Click '+' to add your first task!");
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        emptyLabel.setForeground(settingsManager.getCurrentTheme().getSecondaryTextColor());
        emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);

        mainContainer.add(scrollPane, BorderLayout.CENTER);

        // Status label at the bottom
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainContainer.add(statusLabel, BorderLayout.SOUTH);

        add(mainContainer);

        // Apply theme and load todos
        applyTheme(settingsManager.getCurrentTheme());
        loadTodos();
    }

    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        Theme theme = settingsManager.getCurrentTheme();
        headerPanel.setBackground(theme.getPrimaryColor());
        headerPanel.setPreferredSize(new Dimension(900, 100));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Left side - Title
        JLabel titleLabel = new JLabel(" My TODO List");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);

        // Right side - Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        // Settings button
        JButton settingsBtn = new JButton(" Settings");
        settingsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        settingsBtn.setForeground(Color.WHITE);
        settingsBtn.setBackground(theme.getSecondaryColor());
        settingsBtn.setBorderPainted(false);
        settingsBtn.setFocusPainted(false);
        settingsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        settingsBtn.setPreferredSize(new Dimension(130, 50));
        settingsBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                settingsBtn.setBackground(theme.getSecondaryColor().darker());
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                settingsBtn.setBackground(theme.getSecondaryColor());
            }
        });
        settingsBtn.addActionListener(e -> openSettings());

        // Add Todo button
        JButton addBtn = new JButton("+ Add Todo");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        addBtn.setForeground(Color.WHITE);
        addBtn.setBackground(new Color(46, 204, 113));
        addBtn.setBorderPainted(false);
        addBtn.setFocusPainted(false);
        addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addBtn.setPreferredSize(new Dimension(150, 50));
        addBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                addBtn.setBackground(new Color(39, 174, 96));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                addBtn.setBackground(new Color(46, 204, 113));
            }
        });
        addBtn.addActionListener(e -> addNewTodo());

        buttonsPanel.add(settingsBtn);
        buttonsPanel.add(addBtn);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(buttonsPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(this, settingsManager);
        dialog.setVisible(true);

        if (dialog.needsRestart()) {
            notificationManager.stop();
            notificationManager = new NotificationManager(dbManager, settingsManager, this);
            applyTheme(settingsManager.getCurrentTheme());
        } else {
            notificationManager.restartTimer();
        }
    }

    private void applyTheme(Theme theme) {
        mainContainer.setBackground(theme.getBackgroundColor());

        if (header != null) {
            header.setBackground(theme.getPrimaryColor());

            Component[] components = header.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panel = (JPanel) comp;
                    for (Component btnComp : panel.getComponents()) {
                        if (btnComp instanceof JButton) {
                            JButton btn = (JButton) btnComp;
                            if (btn.getText().contains("Settings")) {
                                btn.setBackground(theme.getSecondaryColor());
                            }
                        }
                    }
                }
            }
        }

        todoListPanel.setBackground(theme.getBackgroundColor());
        scrollPane.getViewport().setBackground(theme.getBackgroundColor());
        emptyLabel.setForeground(theme.getSecondaryTextColor());

        loadTodos();

        revalidate();
        repaint();
    }

    public void loadTodos() {
        todoListPanel.removeAll();

        try {
            ResultSet rs = dbManager.getAllTodos();
            boolean hasTodos = false;

            while (rs.next()) {
                hasTodos = true;
                TodoItem item = new TodoItem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("scheduled_time"),
                        rs.getBoolean("completed")
                );

                TodoPanel panel = new TodoPanel(item, this);
                todoListPanel.add(panel);
                todoListPanel.add(Box.createVerticalStrut(10));
            }

            if (!hasTodos) {
                todoListPanel.add(emptyLabel);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Error loading todos: " + e.getMessage());
        }

        todoListPanel.revalidate();
        todoListPanel.repaint();
    }

    private void addNewTodo() {
        TodoDialog dialog = new TodoDialog(this, null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                dbManager.addTodo(
                        dialog.getTodoTitle(),
                        dialog.getDescription(),
                        dialog.getScheduledTime()
                );
                loadTodos();
                notificationManager.resetNotifications();
                showNotification("Todo added successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
                statusLabel.setText("Error adding todo: " + e.getMessage());
            }
        }
    }

    public void editTodo(TodoItem item) {
        TodoDialog dialog = new TodoDialog(this, item);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                dbManager.updateTodo(
                        item.getId(),
                        dialog.getTodoTitle(),
                        dialog.getDescription(),
                        dialog.getScheduledTime()
                );
                loadTodos();
                notificationManager.resetNotifications();
                showNotification("Todo updated successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
                statusLabel.setText("Error updating todo: " + e.getMessage());
            }
        }
    }

    public void deleteTodo(int id) {
        try {
            dbManager.deleteTodo(id);
            loadTodos();
            showNotification("Todo deleted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Error deleting todo: " + e.getMessage());
        }
    }

    private void showNotification(String message) {
        statusLabel.setText(message);
        new javax.swing.Timer(3000, e -> statusLabel.setText("")).start(); // Auto-clear after 3s
    }

    public DatabaseManager getDbManager() {
        return dbManager;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }

    @Override
    public void dispose() {
        if (notificationManager != null) {
            notificationManager.stop();
        }
        if (dbManager != null) {
            dbManager.close();
        }
        super.dispose();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            TodoApp app = new TodoApp();
            app.setVisible(true);
        });
    }
}
