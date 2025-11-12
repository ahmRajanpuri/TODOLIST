package todolist;

// ==================== Theme.java ====================
import java.awt.Color;
import java.io.Serializable;

public class Theme implements Serializable {
    private String name;
    private Color primaryColor;
    private Color secondaryColor;
    private Color accentColor;
    private Color backgroundColor;
    private Color cardBackground;
    private Color textColor;
    private Color secondaryTextColor;
    
    public Theme(String name, Color primary, Color secondary, Color accent, 
                 Color background, Color cardBg, Color text, Color secondaryText) {
        this.name = name;
        this.primaryColor = primary;
        this.secondaryColor = secondary;
        this.accentColor = accent;
        this.backgroundColor = background;
        this.cardBackground = cardBg;
        this.textColor = text;
        this.secondaryTextColor = secondaryText;
    }
    
    // Predefined themes
    public static Theme getDefaultTheme() {
        return new Theme(
            "Default Blue",
            new Color(52, 73, 94),
            new Color(44, 62, 80),
            new Color(52, 152, 219),
            new Color(240, 242, 245),
            new Color(255, 255, 255),
            new Color(50, 50, 50),
            new Color(120, 120, 120)
        );
    }
    
    public static Theme getDarkTheme() {
        return new Theme(
            "Dark Mode",
            new Color(30, 30, 30),
            new Color(20, 20, 20),
            new Color(66, 165, 245),
            new Color(18, 18, 18),
            new Color(30, 30, 30),
            new Color(230, 230, 230),
            new Color(160, 160, 160)
        );
    }
    
    public static Theme getGreenTheme() {
        return new Theme(
            "Nature Green",
            new Color(27, 94, 32),
            new Color(46, 125, 50),
            new Color(76, 175, 80),
            new Color(232, 245, 233),
            new Color(255, 255, 255),
            new Color(40, 40, 40),
            new Color(100, 100, 100)
        );
    }
    
    public static Theme getPurpleTheme() {
        return new Theme(
            "Royal Purple",
            new Color(74, 20, 140),
            new Color(94, 53, 177),
            new Color(142, 36, 170),
            new Color(243, 229, 245),
            new Color(255, 255, 255),
            new Color(50, 50, 50),
            new Color(120, 120, 120)
        );
    }
    
    public static Theme getOrangeTheme() {
        return new Theme(
            "Sunset Orange",
            new Color(230, 81, 0),
            new Color(245, 124, 0),
            new Color(255, 152, 0),
            new Color(255, 243, 224),
            new Color(255, 255, 255),
            new Color(50, 50, 50),
            new Color(120, 120, 120)
        );
    }
    
    // Getters
    public String getName() { return name; }
    public Color getPrimaryColor() { return primaryColor; }
    public Color getSecondaryColor() { return secondaryColor; }
    public Color getAccentColor() { return accentColor; }
    public Color getBackgroundColor() { return backgroundColor; }
    public Color getCardBackground() { return cardBackground; }
    public Color getTextColor() { return textColor; }
    public Color getSecondaryTextColor() { return secondaryTextColor; }
}

