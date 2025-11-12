package todolist;
// ==================== TodoItem.java ====================
import java.sql.Timestamp;

public class TodoItem {
    private int id;
    private String title;
    private String description;
    private Timestamp scheduledTime;
    private boolean completed;
    
    public TodoItem(int id, String title, String description, Timestamp scheduledTime, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.scheduledTime = scheduledTime;
        this.completed = completed;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Timestamp getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(Timestamp scheduledTime) { this.scheduledTime = scheduledTime; }
    
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
