package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class ImageButton extends JButton {

    private BufferedImage normalImg;
    private BufferedImage hoverImg;
    private boolean hovered = false;

    public ImageButton(String baseName) {
        super("");
        normalImg = AssetLoader.loadImage("ui/" + baseName + ".png");
        hoverImg = AssetLoader.loadImage("ui/" + baseName + "-hover.png");
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(250, 55));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        BufferedImage img = (hovered || isFocusOwner()) ? hoverImg : normalImg;
        if (img == null) img = normalImg;
        if (img != null) {
            g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        }
        if (isFocusOwner()) {
            g2.setColor(new Color(255, 215, 0));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
        }
    }
}
