package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StyledButton extends JButton {

    private boolean hovered = false;
    private boolean pressed = false;
    private static final Color BG_NORMAL = new Color(42, 42, 42);
    private static final Color BG_HOVER = new Color(58, 58, 58);
    private static final Color BG_PRESSED = new Color(26, 26, 26);
    private static final Color BORDER_COLOR = new Color(80, 80, 80);
    private static final Color TEXT_NORMAL = Color.WHITE;
    private static final Color TEXT_HOVER = new Color(255, 215, 0);
    private static final Color FOCUS_COLOR = new Color(255, 215, 0);

    public StyledButton(String text) {
        this(text, 250, 55);
    }

    public StyledButton(String text, int width, int height) {
        super(text);
        setFont(AssetLoader.getPixelFont(24f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(width, height));
        setForeground(TEXT_NORMAL);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
            @Override
            public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override
            public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = pressed ? BG_PRESSED : (hovered || isFocusOwner()) ? BG_HOVER : BG_NORMAL;
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        g2.setColor(BORDER_COLOR);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);

        if (isFocusOwner()) {
            g2.setColor(FOCUS_COLOR);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        }

        g2.setFont(getFont());
        Color textColor = (hovered || isFocusOwner()) ? TEXT_HOVER : TEXT_NORMAL;
        if (!isEnabled()) {
            textColor = new Color(100, 100, 100);
        }
        g2.setColor(textColor);
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(getText())) / 2;
        int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), textX, textY);
    }
}
