package gui;

import dao.UserDAO;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private final LoginFrame loginFrame;
    private final JTextField nameField = UITheme.textField();
    private final JTextField emailField = UITheme.textField();
    private final JTextField phoneField = UITheme.textField();
    private final JPasswordField passwordField = UITheme.passwordField();
    private final JPasswordField confirmField = UITheme.passwordField();
    private final JButton registerButton = UITheme.primaryButton("Register");
    private final JButton backButton = UITheme.secondaryButton("Back to Login");
    private final UserDAO userDAO = new UserDAO();

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        setTitle("Lost & Found Management System - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 700);
        setMinimumSize(new Dimension(520, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BG);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(460, 620));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(5, 6, 5, 6);

        int y = 0;
        gbc.gridy = y++; card.add(UITheme.title("Create account"), gbc);
        gbc.gridy = y++; gbc.insets = new Insets(0, 6, 14, 6);
        card.add(UITheme.subtitle("Register to report and claim lost & found items."), gbc);

        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.gridy = y++; card.add(UITheme.label("Full Name"), gbc);
        gbc.gridy = y++; card.add(nameField, gbc);
        gbc.gridy = y++; card.add(UITheme.label("Email"), gbc);
        gbc.gridy = y++; card.add(emailField, gbc);
        gbc.gridy = y++; card.add(UITheme.label("Phone (optional)"), gbc);
        gbc.gridy = y++; card.add(phoneField, gbc);
        gbc.gridy = y++; card.add(UITheme.label("Password"), gbc);
        gbc.gridy = y++; card.add(passwordField, gbc);
        gbc.gridy = y++; card.add(UITheme.label("Confirm Password"), gbc);
        gbc.gridy = y++; card.add(confirmField, gbc);

        gbc.gridy = y++; gbc.insets = new Insets(16, 6, 6, 6);
        card.add(registerButton, gbc);
        gbc.gridy = y++; gbc.insets = new Insets(6, 6, 6, 6);
        card.add(backButton, gbc);

        root.add(card);
        setContentPane(root);
        bindEvents();
    }

    private void bindEvents() {
        backButton.addActionListener(e -> {
            loginFrame.setVisible(true);
            dispose();
        });
        registerButton.addActionListener(e -> doRegister());
    }

    private void doRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            UITheme.showError(this, "Please fill in all required fields.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            UITheme.showError(this, "Please enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            UITheme.showError(this, "Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            UITheme.showError(this, "Passwords do not match.");
            return;
        }

        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (userDAO.emailExists(email)) {
                    throw new IllegalArgumentException("Email is already registered.");
                }
                User user = new User();
                user.setName(name);
                user.setEmail(email);
                user.setPhone(phone.isEmpty() ? null : phone);
                user.setRole("User");
                userDAO.register(user, password);
                return null;
            }

            @Override
            protected void done() {
                registerButton.setEnabled(true);
                registerButton.setText("Register");
                try {
                    get();
                    UITheme.showInfo(RegisterFrame.this, "Registration successful. You can now log in.");
                    loginFrame.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UITheme.showError(RegisterFrame.this, "Registration failed: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }
}
