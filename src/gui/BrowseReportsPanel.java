package gui;

import dao.CategoryDAO;
import dao.ClaimDAO;
import dao.LocationDAO;
import dao.ReportDAO;
import models.Category;
import models.Location;
import models.Report;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BrowseReportsPanel extends JPanel {
    private final User currentUser;
    private final boolean myReportsOnly;
    private final ReportDAO reportDAO = new ReportDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    private final JTextField searchField = UITheme.textField();
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[]{"All", "Lost", "Found"});
    private final JComboBox<Category> categoryFilter = new JComboBox<>();
    private final JComboBox<Location> locationFilter = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Item", "Type", "Category", "Location", "Reporter", "Status", "Date"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Report> currentReports = new ArrayList<>();

    public BrowseReportsPanel(User currentUser, boolean myReportsOnly) {
        this.currentUser = currentUser;
        this.myReportsOnly = myReportsOnly;
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 16));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = UITheme.title(myReportsOnly ? "My Reports" : "Browse Reports");
        JLabel sub = UITheme.subtitle(myReportsOnly ?
                "View and manage reports you have submitted." :
                "Search lost and found reports and submit ownership claims.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(sub);

        JButton addBtn = UITheme.primaryButton("+ New Report");
        addBtn.addActionListener(e -> openCreateDialog());
        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionBox.setOpaque(false);
        actionBox.add(addBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actionBox, BorderLayout.EAST);
        header.add(buildFilters(), BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildFilters() {
        JPanel filters = UITheme.cardPanel();
        filters.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        searchField.setPreferredSize(new Dimension(220, 38));
        typeFilter.setPreferredSize(new Dimension(120, 38));
        categoryFilter.setPreferredSize(new Dimension(180, 38));
        locationFilter.setPreferredSize(new Dimension(180, 38));

        gbc.gridx = 0; gbc.weightx = 1; filters.add(labeled("Search", searchField), gbc);
        gbc.gridx = 1; gbc.weightx = 0; filters.add(labeled("Type", typeFilter), gbc);
        gbc.gridx = 2; filters.add(labeled("Category", categoryFilter), gbc);
        gbc.gridx = 3; filters.add(labeled("Location", locationFilter), gbc);

        JButton searchBtn = UITheme.primaryButton("Search");
        JButton clearBtn = UITheme.secondaryButton("Clear");
        searchBtn.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            if (categoryFilter.getItemCount() > 0) categoryFilter.setSelectedIndex(0);
            if (locationFilter.getItemCount() > 0) locationFilter.setSelectedIndex(0);
            refresh();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.add(clearBtn);
        btns.add(searchBtn);
        gbc.gridx = 4; gbc.weightx = 0; filters.add(btns, gbc);
        return filters;
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UITheme.label(text), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTableCard() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton viewBtn = UITheme.secondaryButton("View Details");
        JButton claimBtn = UITheme.successButton("Submit Claim");
        JButton editBtn = UITheme.secondaryButton("Edit");
        JButton deleteBtn = UITheme.dangerButton("Delete");

        viewBtn.addActionListener(e -> viewDetails());
        claimBtn.addActionListener(e -> submitClaim());
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());

        actions.add(viewBtn);
        actions.add(claimBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    public void refresh() {
        loadFiltersIfNeeded();
        SwingWorker<List<Report>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Report> doInBackground() throws Exception {
                String keyword = searchField.getText().trim();
                String type = (String) typeFilter.getSelectedItem();
                Category cat = (Category) categoryFilter.getSelectedItem();
                Location loc = (Location) locationFilter.getSelectedItem();
                Integer catId = (cat == null || cat.getCategoryId() == 0) ? null : cat.getCategoryId();
                Integer locId = (loc == null || loc.getLocationId() == 0) ? null : loc.getLocationId();
                List<Report> list = reportDAO.searchReports(keyword, type, catId, locId);
                if (myReportsOnly) {
                    List<Report> mine = new ArrayList<>();
                    for (Report r : list) {
                        if (r.getUserId() == currentUser.getUserId()) mine.add(r);
                    }
                    return mine;
                }
                return list;
            }
            @Override
            protected void done() {
                try {
                    currentReports = get();
                    model.setRowCount(0);
                    for (Report r : currentReports) {
                        model.addRow(new Object[]{
                                r.getReportId(), r.getItemName(), r.getReportType(),
                                r.getCategoryName(), r.getLocationName(), r.getReporterName(),
                                r.getStatus(),
                                r.getReportDate() == null ? "" : r.getReportDate().toString().replace('T', ' ')
                        });
                    }
                } catch (Exception ex) {
                    UITheme.showError(BrowseReportsPanel.this, "Failed to load reports: " + root(ex));
                }
            }
        };
        worker.execute();
    }

    private void loadFiltersIfNeeded() {
        if (categoryFilter.getItemCount() > 0 && locationFilter.getItemCount() > 0) return;
        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                return new Object[]{categoryDAO.getAllCategories(), locationDAO.getAllLocations()};
            }
            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] data = get();
                    List<Category> cats = (List<Category>) data[0];
                    List<Location> locs = (List<Location>) data[1];
                    categoryFilter.removeAllItems();
                    categoryFilter.addItem(new Category(0, "All Categories", null));
                    for (Category c : cats) categoryFilter.addItem(c);
                    locationFilter.removeAllItems();
                    locationFilter.addItem(new Location(0, "All Locations", null));
                    for (Location l : locs) locationFilter.addItem(l);
                } catch (Exception ex) {
                    // filters remain empty; search still works
                    System.err.println("Failed to load filters: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private Report getSelectedReport() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UITheme.showError(this, "Please select a report first.");
            return null;
        }
        return currentReports.get(row);
    }

    private void openCreateDialog() {
        ReportFrame dialog = new ReportFrame(SwingUtilities.getWindowAncestor(this), currentUser, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) refresh();
    }

    private void editSelected() {
        Report r = getSelectedReport();
        if (r == null) return;
        if (!currentUser.isAdmin() && r.getUserId() != currentUser.getUserId()) {
            UITheme.showError(this, "You can only edit your own reports.");
            return;
        }
        ReportFrame dialog = new ReportFrame(SwingUtilities.getWindowAncestor(this), currentUser, r);
        dialog.setVisible(true);
        if (dialog.isSaved()) refresh();
    }

    private void deleteSelected() {
        Report r = getSelectedReport();
        if (r == null) return;
        if (!currentUser.isAdmin() && r.getUserId() != currentUser.getUserId()) {
            UITheme.showError(this, "You can only delete your own reports.");
            return;
        }
        if (!UITheme.confirm(this, "Delete report #" + r.getReportId() + " (" + r.getItemName() + ")?\nThis will also remove related claims/photos/history.")) {
            return;
        }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { reportDAO.deleteReport(r.getReportId()); return null; }
            @Override protected void done() {
                try { get(); UITheme.showInfo(BrowseReportsPanel.this, "Report deleted."); refresh(); }
                catch (Exception ex) { UITheme.showError(BrowseReportsPanel.this, "Delete failed: " + root(ex)); }
            }
        };
        worker.execute();
    }

    private void viewDetails() {
        Report r = getSelectedReport();
        if (r == null) return;
        String msg = "Report ID: " + r.getReportId() +
                "\nItem: " + r.getItemName() +
                "\nType: " + r.getReportType() +
                "\nCategory: " + r.getCategoryName() +
                "\nLocation: " + r.getLocationName() +
                "\nReporter: " + r.getReporterName() +
                "\nStatus: " + r.getStatus() +
                "\nDate: " + (r.getReportDate() == null ? "" : r.getReportDate().toString().replace('T', ' ')) +
                "\n\nDescription:\n" + r.getDescription();
        JTextArea area = new JTextArea(msg, 12, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFont(UITheme.BODY_FONT);
        area.setBackground(UITheme.CARD);
        area.setForeground(UITheme.TEXT);
        area.setCaretColor(UITheme.TEXT);
        JOptionPane.showMessageDialog(this, UITheme.scrollPane(area), "Report Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void submitClaim() {
        Report r = getSelectedReport();
        if (r == null) return;
        if (r.getUserId() == currentUser.getUserId()) {
            UITheme.showError(this, "You cannot claim your own report.");
            return;
        }
        String desc = JOptionPane.showInputDialog(this,
                "Enter claim description/evidence for: " + r.getItemName(),
                "Submit Claim", JOptionPane.PLAIN_MESSAGE);
        if (desc == null) return; // cancelled
        if (desc.trim().isEmpty()) {
            UITheme.showError(this, "Claim description is required.");
            return;
        }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                claimDAO.submitClaim(r.getReportId(), currentUser.getUserId(), desc);
                return null;
            }
            @Override protected void done() {
                try { get(); UITheme.showInfo(BrowseReportsPanel.this, "Claim submitted successfully."); }
                catch (Exception ex) { UITheme.showError(BrowseReportsPanel.this, "Claim failed: " + root(ex)); }
            }
        };
        worker.execute();
    }

    private String root(Exception ex) {
        Throwable t = ex;
        if (t.getCause() != null && t.getCause().getMessage() != null) t = t.getCause();
        return t.getMessage() == null ? "Unknown error" : t.getMessage();
    }
}
