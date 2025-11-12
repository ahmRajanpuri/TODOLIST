package todolist;
// ==================== TodoDialog.java ====================

import javax.swing.*;
import java.awt.*;
import java.sql.Timestamp;
import java.util.Calendar;

public class TodoDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descArea;
    private JSpinner dateSpinner;   // replaced JDateChooser
    private JSpinner timeSpinner;
    private boolean confirmed = false;
    private TodoItem editItem;

    public TodoDialog(JFrame parent, TodoItem editItem) {
        super(parent, editItem == null ? "Add New Todo" : "Edit Todo", true);
        this.editItem = editItem;
        if (editItem != null) {
    System.out.println(" Opening EDIT dialog with existing todo:");
    System.out.println("   Title: " + editItem.getTitle());
    System.out.println("   Description: " + editItem.getDescription());
    System.out.println("   ScheduledTime: " + editItem.getScheduledTime());
} else {
    System.out.println(" Opening ADD dialog (no existing todo)");
}


        setSize(500, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(248, 249, 250));

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title
        mainPanel.add(createLabel("Title *"));
        titleField = new JTextField();
        styleTextField(titleField);
        if (editItem != null) titleField.setText(editItem.getTitle());
        mainPanel.add(titleField);
        mainPanel.add(Box.createVerticalStrut(15));

        // Description
        mainPanel.add(createLabel("Description"));
        descArea = new JTextArea(4, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        if (editItem != null && editItem.getDescription() != null) {
            descArea.setText(editItem.getDescription());
        }
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        mainPanel.add(scrollPane);
        mainPanel.add(Box.createVerticalStrut(15));

        //  Unified date/time initialization
        mainPanel.add(createLabel("Scheduled Date *"));
        java.util.Date initialDate = (editItem != null && editItem.getScheduledTime() != null)
        ? new java.util.Date(editItem.getScheduledTime().getTime())
        : new java.util.Date();

         dateSpinner = new JSpinner(new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH));
         dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "MMM dd, yyyy"));
         dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
         mainPanel.add(dateSpinner);
         mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(createLabel("Scheduled Time *"));
        timeSpinner = new JSpinner(new SpinnerDateModel(initialDate, null, null, Calendar.MINUTE));
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm"));
        timeSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(timeSpinner);


        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(new Color(248, 249, 250));

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        JButton saveBtn = createStyledButton(editItem == null ? "Add Todo" : "Update", new Color(46, 204, 113));

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(70, 70, 70));
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 40));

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

    private boolean validateInput() {
        if (titleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a title!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (dateSpinner.getValue() == null) {
            JOptionPane.showMessageDialog(this, "Please select a date!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getTodoTitle() {
        return titleField.getText().trim();
    }

    public String getDescription() {
        return descArea.getText().trim();
    }

    //  Updated getScheduledTime() using the date and time spinners
    public Timestamp getScheduledTime() {
        Calendar cal = Calendar.getInstance();
        cal.setTime((java.util.Date) dateSpinner.getValue());

        Calendar timeCal = Calendar.getInstance();
        timeCal.setTime((java.util.Date) timeSpinner.getValue());

        cal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
        cal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
        cal.set(Calendar.SECOND, 0);

        return new Timestamp(cal.getTimeInMillis());
    }
}
