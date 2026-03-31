package main.ui.components;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class MenuKeyHandler extends KeyAdapter {

    private final List<JComponent> navigables;
    private int focusIndex = 0;

    public MenuKeyHandler(List<JComponent> navigables) {
        this.navigables = navigables;
    }

    public void install(JComponent container) {
        container.setFocusable(true);
        container.addKeyListener(this);
        for (JComponent c : navigables) {
            c.addKeyListener(this);
        }
        if (!navigables.isEmpty()) {
            navigables.get(0).requestFocusInWindow();
        }
    }

    public void resetFocus() {
        focusIndex = 0;
        if (!navigables.isEmpty()) {
            navigables.get(0).requestFocusInWindow();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (navigables.isEmpty()) return;
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_RIGHT) {
            focusIndex = (focusIndex + 1) % navigables.size();
            navigables.get(focusIndex).requestFocusInWindow();
            e.consume();
        } else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_LEFT) {
            focusIndex = (focusIndex - 1 + navigables.size()) % navigables.size();
            navigables.get(focusIndex).requestFocusInWindow();
            e.consume();
        } else if (code == KeyEvent.VK_ENTER) {
            JComponent focused = navigables.get(focusIndex);
            if (focused instanceof AbstractButton) {
                ((AbstractButton) focused).doClick();
                e.consume();
            }
        }
    }
}
