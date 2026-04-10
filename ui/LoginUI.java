package ui;

import security.Authenticator;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel errorLabel;
    private Authenticator authenticator;
    private Runnable onLoginSuccess;

    public LoginUI(Runnable onLoginSuccess) {
        this.authenticator = new Authenticator();
        this.onLoginSuccess = onLoginSuccess;
        initUI();
    }

    private void initUI() {
        setTitle("Case Management System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 243, 248));
        mainPanel.setPreferredSize(screen);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 255, 255));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(50, 60, 50, 60)
        ));
        card.setPreferredSize(new Dimension(460, 480));
        card.setMaximumSize(new Dimension(460, 480));

        JLabel systemTitle = new JLabel("Case Management System");
        systemTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        systemTitle.setForeground(new Color(30, 40, 55));
        systemTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel systemSubtitle = new JLabel("Legal Consultant Portal");
        systemSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        systemSubtitle.setForeground(new Color(100, 115, 135));
        systemSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 218, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loginHeading = new JLabel("Sign In");
        loginHeading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        loginHeading.setForeground(new Color(30, 40, 55));
        loginHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = styledField();
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setBackground(new Color(240, 243, 248));
        passwordField.setForeground(new Color(50, 65, 85));
        passwordField.setCaretColor(new Color(30, 40, 55));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(200, 80, 80));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(59, 130, 246));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(systemTitle);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(systemSubtitle);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(loginHeading);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(fieldLabel("Username"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(usernameField);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(fieldLabel("Password"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(passwordField);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(errorLabel);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(loginButton);

        mainPanel.add(card);
        setContentPane(mainPanel);
        setVisible(true);

        loginButton.addActionListener(e -> handleLogin());
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        });
        usernameField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter your username and password.");
            return;
        }

        if (authenticator.authenticateUser(username, password)) {
            dispose();
            onLoginSuccess.run();
        } else {
            errorLabel.setText("Invalid username or password. Please try again.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private JTextField styledField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(240, 243, 248));
        field.setForeground(new Color(50, 65, 85));
        field.setCaretColor(new Color(30, 40, 55));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        return field;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(100, 115, 135));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
}