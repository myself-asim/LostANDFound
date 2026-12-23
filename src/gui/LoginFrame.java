package gui;

import dao.UserDAO;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = UITheme.textField();
    private final JPasswordField passwordField = UITheme.passwordField();
    private final JButton loginButton = UITheme.primaryButton("Login");
    private final JButton registerButton = UITheme.secondaryButton("Create Account");
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Lost & Found Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(UITheme.BG);

        root.add(buildBrandPanel());
        root.add(buildFormPanel());

        setContentPane(root);
        bindEvents();
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.PRIMARY);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JComponent logo = UITheme.logoBadge(110);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel app = new JLabel("Lost & Found");
        app.setFont(new Font("SansSerif", Font.BOLD, 26));
        app.setForeground(Color.WHITE);
        app.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel app2 = new JLabel("Management System");
        app2.setFont(new Font("SansSerif", Font.BOLD, 20));
        app2.setForeground(new Color(225, 240, 236));
        app2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='width:320px;'>Report lost items, post found items, and track ownership claims in one secure university portal.</div></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 15));
        desc.setForeground(new Color(244, 251, 249));
        desc.setBorder(new EmptyBorder(20, 0, 0, 0));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("<html><div style='width:320px;'><br/>Demo accounts:<br/>Admin: admin@university.edu / admin123<br/>User: ali.raza@university.edu / password123</div></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 13));
        hint.setForeground(new Color(225, 240, 236));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(logo);
        content.add(Box.createVerticalStrut(14));
        content.add(app);
        content.add(Box.createVerticalStrut(4));
        content.add(app2);
        content.add(desc);
        content.add(hint);

        panel.add(content);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(420, 420));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(6, 6, 6, 6);

        JLabel title = UITheme.title("Welcome back");
        JLabel subtitle = UITheme.subtitle("Sign in to manage lost and found reports.");

        gbc.gridy = 0;
        card.add(title, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 6, 18, 6);
        card.add(subtitle, gbc);

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridy = 2;
        card.add(UITheme.label("Email"), gbc);
        gbc.gridy = 3;
        emailField.setPreferredSize(new Dimension(320, 40));
        card.add(emailField, gbc);

        gbc.gridy = 4;
        card.add(UITheme.label("Password"), gbc);
        gbc.gridy = 5;
        passwordField.setPreferredSize(new Dimension(320, 40));
        card.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(18, 6, 6, 6);
        loginButton.setPreferredSize(new Dimension(320, 42));
        card.add(loginButton, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(6, 6, 6, 6);
        registerButton.setPreferredSize(new Dimension(320, 42));
        card.add(registerButton, gbc);

        final JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.setBorder(new EmptyBorder(40, 0, 0, 0));
        holder.add(card);
        panel.add(holder);

        // Simple slide-in animation
        final Timer slide = new Timer(15, null);
        slide.addActionListener(e -> {
            Insets insets = ((EmptyBorder) holder.getBorder()).getBorderInsets();
            if (insets.top <= 0) {
                holder.setBorder(new EmptyBorder(0, 0, 0, 0));
                holder.revalidate();
                holder.repaint();
                slide.stop();
            } else {
                int next = Math.max(0, insets.top - 4);
                holder.setBorder(new EmptyBorder(next, 0, 0, 0));
                holder.revalidate();
                holder.repaint();
            }
        });
        slide.start();

        return panel;
    }

    private void bindEvents() {
        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> {
            RegisterFrame registerFrame = new RegisterFrame(this);
            registerFrame.setVisible(true);
            setVisible(false);
        });
        getRootPane().setDefaultButton(loginButton);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            UITheme.showError(this, "Please enter email and password.");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.authenticate(email, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Login");
                try {
                    User user = get();
                    if (user == null) {
                        UITheme.showError(LoginFrame.this, "Invalid email or password.");
                        return;
                    }
                    DashboardFrame dashboard = new DashboardFrame(user);
                    dashboard.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    UITheme.showError(LoginFrame.this, "Login failed: " + rootMessage(ex));
                }
            }
        };
        worker.execute();
    }

    private String rootMessage(Exception ex) {
        Throwable t = ex;
        if (t.getCause() != null && t.getCause().getMessage() != null) {
            t = t.getCause();
        }
        return t.getMessage() == null ? "Unknown error" : t.getMessage();
    }
}
