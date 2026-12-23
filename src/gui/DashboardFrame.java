package gui;

import dao.ReportDAO;
import models.Report;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class DashboardFrame extends JFrame {
    private final User currentUser;
    private final ReportDAO reportDAO = new ReportDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final JLabel lostValue = statValueLabel();
    private final JLabel foundValue = statValueLabel();
    private final JLabel pendingValue = statValueLabel();
    private final JLabel resolvedValue = statValueLabel();

    private final DefaultTableModel recentModel = new DefaultTableModel(
            new Object[]{"ID", "Item", "Type", "Category", "Location", "Status", "Date"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable recentTable = new JTable(recentModel);

    private BrowseReportsPanel browsePanel;
    private ClaimsPanel claimsPanel;
    private AdminPanel adminPanel;

    public DashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Lost & Found Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainArea(), BorderLayout.CENTER);
        setContentPane(root);

        showCard("home");
        refreshDashboard();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(20, 20, 20, 20));

        JComponent logo = UITheme.logoBadge(100);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = new JLabel("Lost & Found");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(UITheme.PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Report. Match. Reclaim.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(UITheme.SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(8));
        brand.add(title);
        brand.add(Box.createVerticalStrut(2));
        brand.add(sub);

        sidebar.add(brand);
        sidebar.add(navButton("Dashboard", "home"));
        sidebar.add(navButton("Browse Reports", "browse"));
        sidebar.add(navButton("My Reports", "myreports"));
        sidebar.add(navButton("Claims", "claims"));
        if (currentUser.isAdmin()) {
            sidebar.add(navButton("Admin Panel", "admin"));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(200, 42));
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.setFont(UITheme.BUTTON_FONT);
        logout.setBackground(UITheme.SIDEBAR);
        logout.setForeground(UITheme.DANGER);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(242, 210, 208), 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> logout());

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(20, 20, 20, 20));
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(logout);
        sidebar.add(bottom);

        return sidebar;
    }

    private JButton navButton(String text, String card) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(220, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setForeground(UITheme.TEXT);
        btn.setBackground(UITheme.SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showCard(card));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(new Color(239, 246, 244)); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(UITheme.SIDEBAR); }
        });
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setMaximumSize(new Dimension(240, 48));
        wrap.setBorder(new EmptyBorder(2, 10, 2, 10));
        wrap.add(btn, BorderLayout.CENTER);
        // Add wrap as component; but we need to return button. Easier to style directly.
        // We'll just add the button with margins using a wrapper panel in sidebar.
        // Simpler: set alignment and add directly.
        btn.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(2, 10, 2, 10),
                new EmptyBorder(10, 14, 10, 14)));
        return btn;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(16, 24, 16, 24)));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcome.setForeground(UITheme.TEXT);
        JLabel role = new JLabel(currentUser.getRole() + " • " + currentUser.getEmail());
        role.setFont(UITheme.SUBTITLE_FONT);
        role.setForeground(UITheme.SECONDARY);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        role.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(welcome);
        left.add(Box.createVerticalStrut(2));
        left.add(role);

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshCurrentCard());

        topBar.add(left, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        contentPanel.setBackground(UITheme.BG);
        contentPanel.add(buildHomePanel(), "home");

        browsePanel = new BrowseReportsPanel(currentUser, false);
        contentPanel.add(browsePanel, "browse");

        BrowseReportsPanel myReportsPanel = new BrowseReportsPanel(currentUser, true);
        contentPanel.add(myReportsPanel, "myreports");
        // store reference by name via client property
        contentPanel.putClientProperty("myReportsPanel", myReportsPanel);

        claimsPanel = new ClaimsPanel(currentUser);
        contentPanel.add(claimsPanel, "claims");

        if (currentUser.isAdmin()) {
            adminPanel = new AdminPanel(currentUser);
            contentPanel.add(adminPanel, "admin");
        }

        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildHomePanel() {
        JPanel home = new JPanel(new BorderLayout(0, 16));
        home.setBackground(UITheme.BG);
        home.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 16));
        statsRow.setOpaque(false);
        statsRow.add(statCard("Lost Reports", lostValue, UITheme.DANGER));
        statsRow.add(statCard("Found Reports", foundValue, UITheme.PRIMARY));
        statsRow.add(statCard("Pending Claims", pendingValue, UITheme.WARNING));
        statsRow.add(statCard("Resolved Reports", resolvedValue, UITheme.SUCCESS));

        JPanel tableCard = UITheme.cardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        JLabel recentTitle = new JLabel("Recent Reports");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        recentTitle.setForeground(UITheme.TEXT);
        tableCard.add(recentTitle, BorderLayout.NORTH);

        UITheme.styleTable(recentTable);
        tableCard.add(UITheme.scrollPane(recentTable), BorderLayout.CENTER);

        home.add(statsRow, BorderLayout.NORTH);
        home.add(tableCard, BorderLayout.CENTER);
        return home;
    }

    private JPanel statCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)));

        JLabel t = new JLabel(title);
        t.setFont(UITheme.SUBTITLE_FONT);
        t.setForeground(UITheme.SECONDARY);

        valueLabel.setForeground(accent);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(40, 4));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(t, BorderLayout.NORTH);
        top.add(valueLabel, BorderLayout.CENTER);

        card.add(top, BorderLayout.CENTER);
        card.add(accentBar, BorderLayout.SOUTH);
        return card;
    }

    private JLabel statValueLabel() {
        JLabel l = new JLabel("0");
        l.setFont(new Font("SansSerif", Font.BOLD, 32));
        l.setForeground(UITheme.TEXT);
        l.setBorder(new EmptyBorder(8, 0, 8, 0));
        return l;
    }

    public void showCard(String name) {
        cardLayout.show(contentPanel, name);
        refreshCard(name);
    }

    private void refreshCurrentCard() {
        // Refresh home and visible panel based on common cases
        refreshDashboard();
        if (browsePanel != null) browsePanel.refresh();
        BrowseReportsPanel my = (BrowseReportsPanel) contentPanel.getClientProperty("myReportsPanel");
        if (my != null) my.refresh();
        if (claimsPanel != null) claimsPanel.refresh();
        if (adminPanel != null) adminPanel.refresh();
    }

    private void refreshCard(String name) {
        switch (name) {
            case "home": refreshDashboard(); break;
            case "browse": if (browsePanel != null) browsePanel.refresh(); break;
            case "myreports":
                BrowseReportsPanel my = (BrowseReportsPanel) contentPanel.getClientProperty("myReportsPanel");
                if (my != null) my.refresh();
                break;
            case "claims": if (claimsPanel != null) claimsPanel.refresh(); break;
            case "admin": if (adminPanel != null) adminPanel.refresh(); break;
        }
    }

    public void refreshDashboard() {
        SwingWorker<Map<String, Integer>, Void> statsWorker = new SwingWorker<>() {
            List<Report> recent;
            @Override
            protected Map<String, Integer> doInBackground() throws Exception {
                recent = reportDAO.getRecentReports(10);
                return reportDAO.getDashboardStats();
            }
            @Override
            protected void done() {
                try {
                    Map<String, Integer> stats = get();
                    lostValue.setText(String.valueOf(stats.getOrDefault("lost", 0)));
                    foundValue.setText(String.valueOf(stats.getOrDefault("found", 0)));
                    pendingValue.setText(String.valueOf(stats.getOrDefault("pendingClaims", 0)));
                    resolvedValue.setText(String.valueOf(stats.getOrDefault("resolved", 0)));

                    recentModel.setRowCount(0);
                    for (Report r : recent) {
                        recentModel.addRow(new Object[]{
                                r.getReportId(),
                                r.getItemName(),
                                r.getReportType(),
                                r.getCategoryName(),
                                r.getLocationName(),
                                r.getStatus(),
                                r.getReportDate() == null ? "" : r.getReportDate().toString().replace('T', ' ')
                        });
                    }
                } catch (Exception ex) {
                    // Show silently on dashboard; user can refresh. But still report once.
                    System.err.println("Dashboard refresh failed: " + ex.getMessage());
                }
            }
        };
        statsWorker.execute();
    }

    private void logout() {
        if (UITheme.confirm(this, "Log out of the system?")) {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
            dispose();
        }
    }
}
