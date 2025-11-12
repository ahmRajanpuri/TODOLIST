package todolist;
// ==================== TodoPanel.java ====================
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;

public class TodoPanel extends JPanel {
    private TodoItem item;
    private TodoApp parent;
    private JCheckBox checkBox;
    private JLabel titleLabel;
    private JLabel timeLabel;
    private JButton editBtn;
    private JButton deleteBtn;
    private boolean isHovered = false;
    
    public TodoPanel(TodoItem item, TodoApp parent) {
        this.item = item;
        this.parent = parent;
        
        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(700, 80));
        setMaximumSize(new Dimension(800, 80));
        setBackground(new Color(255, 255, 255));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Left panel with checkbox and text
        JPanel leftPanel = new JPanel(new BorderLayout(10, 5));
        leftPanel.setOpaque(false);
        
        checkBox = new JCheckBox();
        checkBox.setSelected(item.isCompleted());
        checkBox.setFocusPainted(false);
        checkBox.setBackground(new Color(255, 255, 255));
        checkBox.addActionListener(e -> toggleComplete());
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        titleLabel = new JLabel(item.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(item.isCompleted() ? new Color(150, 150, 150) : new Color(50, 50, 50));
        
        String descText = item.getDescription() != null && !item.getDescription().isEmpty() 
            ? item.getDescription() : "No description";
        JLabel descLabel = new JLabel(descText);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(new Color(120, 120, 120));
        
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(descLabel);
        
        leftPanel.add(checkBox, BorderLayout.WEST);
        leftPanel.add(textPanel, BorderLayout.CENTER);
        
        // Right panel with time and buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm");
        timeLabel = new JLabel(sdf.format(item.getScheduledTime()));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeLabel.setForeground(new Color(100, 100, 100));
        
        editBtn = createStyledButton("Edit", new Color(52, 152, 219));
        deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        
        editBtn.addActionListener(e -> parent.editTodo(item));
        deleteBtn.addActionListener(e -> parent.deleteTodo(item.getId()));
        
        rightPanel.add(timeLabel);
        rightPanel.add(editBtn);
        rightPanel.add(deleteBtn);
        
        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
        // Hover effect
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                setBackground(new Color(248, 249, 250));
                animateScale(1.02f);
            }
            
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                setBackground(new Color(255, 255, 255));
                animateScale(1.0f);
            }
        });
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(70, 30));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }
    
    private void toggleComplete() {
        try {
            parent.getDbManager().toggleComplete(item.getId(), checkBox.isSelected());
            titleLabel.setForeground(checkBox.isSelected() ? new Color(150, 150, 150) : new Color(50, 50, 50));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void animateScale(float targetScale) {
        Timer timer = new Timer(10, null);
        final float[] currentScale = {1.0f};
        final float step = (targetScale - currentScale[0]) / 10;
        
        timer.addActionListener(e -> {
            currentScale[0] += step;
            if ((step > 0 && currentScale[0] >= targetScale) || (step < 0 && currentScale[0] <= targetScale)) {
                currentScale[0] = targetScale;
                ((Timer)e.getSource()).stop();
            }
            revalidate();
            repaint();
        });
        timer.start();
    }
}