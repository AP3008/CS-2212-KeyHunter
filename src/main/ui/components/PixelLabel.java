package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;

public class PixelLabel extends JLabel {

    public PixelLabel(String text, float fontSize) {
        super(text);
        setFont(AssetLoader.getPixelFont(fontSize));
        setForeground(Color.WHITE);
        setHorizontalAlignment(SwingConstants.CENTER);
    }

    public PixelLabel(String text, float fontSize, Color color) {
        super(text);
        setFont(AssetLoader.getPixelFont(fontSize));
        setForeground(color);
        setHorizontalAlignment(SwingConstants.CENTER);
    }

    public void setFontSize(float size) {
        setFont(AssetLoader.getPixelFont(size));
    }
}
