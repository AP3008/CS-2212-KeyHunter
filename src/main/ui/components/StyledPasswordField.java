package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;

public class StyledPasswordField extends JPasswordField {

    public StyledPasswordField(int columns) {
        super(columns);
        setFont(AssetLoader.getPixelFont(18f));
        setBackground(new Color(30, 30, 30));
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setEchoChar('*');
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        setPreferredSize(new Dimension(300, 45));
    }
}
