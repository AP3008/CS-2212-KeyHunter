package main.ui.components;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * A {@link java.awt.event.KeyAdapter} that provides keyboard navigation between a fixed,
 * ordered list of focusable {@link JComponent} elements in a menu screen.
 *
 * <p>Navigation behaviour:
 * <ul>
 *   <li><b>DOWN / RIGHT arrow</b> — moves focus to the next component in the list,
 *       wrapping from the last element back to the first.</li>
 *   <li><b>UP / LEFT arrow</b> — moves focus to the previous component, wrapping from
 *       the first element to the last.</li>
 *   <li><b>ENTER</b> — if the currently focused component is an {@link AbstractButton},
 *       programmatically clicks it via {@link AbstractButton#doClick()}.</li>
 * </ul>
 * All handled key events are consumed so that they do not propagate further.</p>
 *
 * <p>The handler is registered on both the container component and each individual
 * navigable component via {@link #install(JComponent)}, so that key events are captured
 * regardless of which component currently holds focus.</p>
 *
 * <p>Used in {@code MainMenuScreen} and {@code PlayerScreen} to support full
 * keyboard-only navigation of their button lists.</p>
 *
 * @author
 */
public class MenuKeyHandler extends KeyAdapter {

    /**
     * The ordered list of components that can receive focus during keyboard navigation.
     * Navigation wraps around both ends of this list.
     */
    private final List<JComponent> navigables;

    /**
     * The index into {@link #navigables} of the component that currently has (or should
     * receive) keyboard focus. Reset to {@code 0} by {@link #resetFocus()}.
     */
    private int focusIndex = 0;

    /**
     * Constructs a {@code MenuKeyHandler} for the given ordered list of navigable components.
     *
     * <p>After construction, call {@link #install(JComponent)} to attach key listeners.
     * The handler does not register itself during construction.</p>
     *
     * @param navigables the ordered list of {@link JComponent} elements between which
     *                   keyboard focus will cycle; must not be {@code null}
     */
    public MenuKeyHandler(List<JComponent> navigables) {
        this.navigables = navigables;
    }

    /**
     * The container component that this handler was most recently installed on, or
     * {@code null} if {@link #uninstall()} has been called since the last {@link #install}.
     */
    private JComponent installedContainer;

    /**
     * Installs this key handler on the given container and all navigable components.
     *
     * <p>The container is made focusable so it can receive raw key events. The handler
     * is added as a {@link java.awt.event.KeyListener} to both the container and every
     * component in the {@link #navigables} list, ensuring key events are captured
     * regardless of which component currently holds focus. {@link #resetFocus()} is
     * called immediately to move focus to the first navigable component.</p>
     *
     * @param container the parent {@link JComponent} (e.g. the screen's root panel) on
     *                  which the key listener should also be registered
     */
    public void install(JComponent container) {
        container.setFocusable(true);
        container.addKeyListener(this);
        installedContainer = container;
        for (JComponent c : navigables) {
            c.addKeyListener(this);
        }
        resetFocus();
    }

    /**
     * Removes this key handler from the installed container and all navigable components.
     *
     * <p>If {@link #install(JComponent)} has not been called, or if this method has already
     * been called since the last install, this method is a no-op for the container.
     * After this call, {@link #installedContainer} is set to {@code null}.</p>
     */
    public void uninstall() {
        if (installedContainer != null) {
            installedContainer.removeKeyListener(this);
        }
        for (JComponent c : navigables) {
            c.removeKeyListener(this);
        }
        installedContainer = null;
    }

    /**
     * Resets the internal focus index to {@code 0} and requests focus on the first
     * navigable component via {@link SwingUtilities#invokeLater(Runnable)}.
     *
     * <p>Called automatically by {@link #install(JComponent)}. Screen classes may also
     * call this directly whenever the screen is shown to ensure the first button is
     * highlighted on entry.</p>
     */
    public void resetFocus() {
        focusIndex = 0;
        if (!navigables.isEmpty()) {
            SwingUtilities.invokeLater(() -> navigables.get(0).requestFocusInWindow());
        }
    }

    /**
     * Handles arrow-key navigation and ENTER activation within the navigable component list.
     *
     * <p>Key mappings:
     * <ul>
     *   <li>{@link KeyEvent#VK_DOWN} / {@link KeyEvent#VK_RIGHT} — advance focus index
     *       (wraps to 0 after the last element) and request focus on the new component.</li>
     *   <li>{@link KeyEvent#VK_UP} / {@link KeyEvent#VK_LEFT} — retreat focus index
     *       (wraps to the last element before the first) and request focus.</li>
     *   <li>{@link KeyEvent#VK_ENTER} — if the focused component is an
     *       {@link AbstractButton}, calls {@link AbstractButton#doClick()} to trigger its
     *       action.</li>
     * </ul>
     * All handled events are consumed via {@link KeyEvent#consume()} to prevent further
     * processing by the Swing focus subsystem.</p>
     *
     * @param e the {@link KeyEvent} received from the registered component or container
     */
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
