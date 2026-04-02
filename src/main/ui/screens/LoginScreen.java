package main.ui.screens;

import main.account.AccountManager;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;

public class LoginScreen extends BackgroundPanel implements Refreshable {

    private ScreenManager screenManager;
    private StyledTextField usernameField;
    private StyledPasswordField passwordField;
    private PixelLabel errorLabel;
    private MenuKeyHandler keyHandler;

    public LoginScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
        setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(0, 0, 0, 180));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        formPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Login", 48f);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel userLabel = new PixelLabel("Username", 22f);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new StyledTextField(15);
        usernameField.setMaximumSize(new Dimension(300, 45));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel passLabel = new PixelLabel("Password", 22f);
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = new StyledPasswordField(15);
        passwordField.setMaximumSize(new Dimension(300, 45));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel = new PixelLabel(" ", 18f, new Color(255, 80, 80));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton loginBtn = new StyledButton("Login");
        loginBtn.setMaximumSize(new Dimension(250, 55));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(userLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(passLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(errorLabel);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(loginBtn);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(backBtn);

        add(formPanel);

        ActionListener loginAction = e -> attemptLogin();
        loginBtn.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);

        backBtn.addActionListener(e -> {
            clearFields();
            screenManager.showScreen(ScreenManager.MAIN_MENU);
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(usernameField, passwordField, loginBtn, backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearFields();
                screenManager.showScreen(ScreenManager.MAIN_MENU);
            }
        });
    }

    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password");
            return;
        }

        AccountManager am = screenManager.getAccountManager();
        boolean success = am.login(username, password);

        if (success) {
            screenManager.getSoundManager().applySettings(am.getCurrentPlayer().getSettings());
            clearFields();
            screenManager.showScreen(ScreenManager.PLAYER);
        } else {
            errorLabel.setText("Invalid username or password");
            passwordField.setText("");
        }
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }
}
