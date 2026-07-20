package elements;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AttributeButton extends JToggleButton {

    private static final long serialVersionUID = 1L;

    private static final Font SHORTCUT_FONT =
            new Font("Segoe UI", Font.BOLD, 35);

    private static final Font VALUE_FONT =
            new Font("Segoe UI", Font.BOLD, 30);

    private final char shortcut;
    private final String value;
    

    public AttributeButton(char shortcut, String value) {

        this.shortcut = shortcut;
        this.value = value;

        // Bigger button for 30pt fonts
//        setPreferredSize(new Dimension(240, 110));

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        setBorder(new EmptyBorder(12, 12, 12, 12));

        
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();
        
        Color bg = g2.getBackground();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // ================= Background =================

        if (isSelected()) {
            g2.setColor(new Color(247, 248, 20));
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(238, 239, 136));
        } else {
            g2.setColor(bg);
        }
        

        g2.fillRoundRect(0, 0, width - 1, height - 1, 20, 20);

        // ================= Border =================

        if (isSelected()) {
            g2.setColor(new Color(210, 170, 0));
        } else {
            g2.setColor(new Color(210, 210, 210));
        }

        g2.drawRoundRect(0, 0, width - 1, height - 1, 20, 20);

        // ================= Shortcut =================

        g2.setFont(SHORTCUT_FONT);
        g2.setColor(new Color(220, 53, 69));

        String shortcutText = "( " + shortcut + " )";

        FontMetrics shortcutFM = g2.getFontMetrics();

        int shortcutX =
                (width - shortcutFM.stringWidth(shortcutText)) / 2;

        // More top padding
        int shortcutY = 40;

        g2.drawString(shortcutText, shortcutX, shortcutY);

        // ================= Divider =================

        int dividerY = shortcutY + 15;

        g2.setColor(new Color(225, 225, 225));
        g2.drawLine(5, dividerY, width - 5, dividerY);

        // ================= Value =================

        g2.setFont(VALUE_FONT);
        g2.setColor(new Color(40, 40, 40));

        FontMetrics valueFM = g2.getFontMetrics();

        int valueX =
                (width - valueFM.stringWidth(value)) / 2;

        // More spacing below divider
        int valueY = dividerY + 30;

        g2.drawString(value, valueX, valueY);

        g2.dispose();
    }
}