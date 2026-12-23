package gui;

import dao.*;
import models.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel {
    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    // Users
    private final DefaultTableModel usersModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Email", "Phone", "Role", "Created At"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable usersTable = new JTable(usersModel);
    private List<User> users = new ArrayList<>();

    // Categories
    private final DefaultTableModel catModel = new DefaultTableModel(
            new Object[]{"ID", "Category Name", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable catTable = new JTable(catModel);
    private List<Category> categories = new ArrayList<>();

    // Locations
    private final DefaultTableModel locModel = new DefaultTableModel(
            new Object[]{"ID", "Location Name", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable locTable = new JTable(locModel);
    private List<Location> locations = new ArrayList<>();

    // Reports
    private final DefaultTableModel reportModel = new DefaultTableModel(
            new Object[]{"ID", "Item", "Type", "Reporter", "Category", "Location", "Status", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable reportTable = new JTable(reportModel);
    private List<Report> reports = new ArrayList<>();

    public AdminPanel(User currentUser) {
        this.currentUser = currentUser;
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = UITheme.title("Admin Panel");
        JLabel sub = UITheme.subtitle("Manage users, categories, locations, and report statuses.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title); header.add(Box.createVerticalStrut(4)); header.add(sub);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.BODY_FONT);
        tabs.addTab("Users", buildUsersTab());
        tabs.addTab("Categories", buildCategoriesTab());
        tabs.addTab("Locations", buildLocationsTab());
        tabs.addTab("Reports", buildReportsTab());
        add(tabs, BorderLayout.CENTER);
    }

    public void refresh() {
        loadUsers();
        loadCategories();
        loadLocations();
        loadReports();
    }

    // ---------- Users ----------
    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        UITheme.styleTable(usersTable);
        panel.add(UITheme.scrollPane(usersTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton makeAdmin = UITheme.primaryButton("Make Admin");
        JButton makeUser = UITheme.secondaryButton("Make User");
        JButton delete = UITheme.dangerButton("Delete User");
        refresh.addActionListener(e -> loadUsers());
        makeAdmin.addActionListener(e -> updateSelectedUserRole("Admin"));
        makeUser.addActionListener(e -> updateSelectedUserRole("User"));
        delete.addActionListener(e -> deleteSelectedUser());
        actions.add(refresh); actions.add(makeUser); actions.add(makeAdmin); actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadUsers() {
        SwingWorker<List<User>, Void> w = new SwingWorker<>() {
            @Override protected List<User> doInBackground() throws Exception { return userDAO.getAllUsers(); }
            @Override protected void done() {
                try {
                    users = get(); usersModel.setRowCount(0);
                    for (User u : users) {
                        usersModel.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(),
                                u.getCreatedAt() == null ? "" : u.getCreatedAt().toString().replace('T', ' ')});
                    }
                } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Load users failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private void updateSelectedUserRole(String role) {
        int row = usersTable.getSelectedRow();
        if (row < 0) { UITheme.showError(this, "Select a user first."); return; }
        User u = users.get(row);
        if (u.getUserId() == currentUser.getUserId()) { UITheme.showError(this, "You cannot change your own role."); return; }
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { userDAO.updateRole(u.getUserId(), role); return null; }
            @Override protected void done() {
                try { get(); loadUsers(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Update failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private void deleteSelectedUser() {
        int row = usersTable.getSelectedRow();
        if (row < 0) { UITheme.showError(this, "Select a user first."); return; }
        User u = users.get(row);
        if (u.getUserId() == currentUser.getUserId()) { UITheme.showError(this, "You cannot delete your own account."); return; }
        if (!UITheme.confirm(this, "Delete user " + u.getName() + "?")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { userDAO.deleteUser(u.getUserId()); return null; }
            @Override protected void done() {
                try { get(); UITheme.showInfo(AdminPanel.this, "User deleted."); loadUsers(); }
                catch (Exception ex) { UITheme.showError(AdminPanel.this, "Delete failed: " + root(ex)); }
            }
        }; w.execute();
    }

    // ---------- Categories ----------
    private JPanel buildCategoriesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        UITheme.styleTable(catTable);
        panel.add(UITheme.scrollPane(catTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton add = UITheme.primaryButton("Add");
        JButton edit = UITheme.secondaryButton("Edit");
        JButton delete = UITheme.dangerButton("Delete");
        refresh.addActionListener(e -> loadCategories());
        add.addActionListener(e -> addCategory());
        edit.addActionListener(e -> editCategory());
        delete.addActionListener(e -> deleteCategory());
        actions.add(refresh); actions.add(add); actions.add(edit); actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadCategories() {
        SwingWorker<List<Category>, Void> w = new SwingWorker<>() {
            @Override protected List<Category> doInBackground() throws Exception { return categoryDAO.getAllCategories(); }
            @Override protected void done() {
                try { categories = get(); catModel.setRowCount(0);
                    for (Category c : categories) catModel.addRow(new Object[]{c.getCategoryId(), c.getCategoryName(), c.getDescription()});
                } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Load categories failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private void addCategory() {
        JTextField name = UITheme.textField(); JTextField desc = UITheme.textField();
        Object[] form = {"Category Name:", name, "Description:", desc};
        if (JOptionPane.showConfirmDialog(this, form, "Add Category", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty()) { UITheme.showError(this, "Category name is required."); return; }
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { categoryDAO.addCategory(name.getText(), desc.getText()); return null; }
            @Override protected void done() { try { get(); loadCategories(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Add failed: " + root(ex)); } }
        }; w.execute();
    }

    private void editCategory() {
        int row = catTable.getSelectedRow(); if (row < 0) { UITheme.showError(this, "Select a category first."); return; }
        Category c = categories.get(row);
        JTextField name = UITheme.textField(); name.setText(c.getCategoryName());
        JTextField desc = UITheme.textField(); desc.setText(c.getDescription());
        Object[] form = {"Category Name:", name, "Description:", desc};
        if (JOptionPane.showConfirmDialog(this, form, "Edit Category", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { categoryDAO.updateCategory(c.getCategoryId(), name.getText(), desc.getText()); return null; }
            @Override protected void done() { try { get(); loadCategories(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Update failed: " + root(ex)); } }
        }; w.execute();
    }

    private void deleteCategory() {
        int row = catTable.getSelectedRow(); if (row < 0) { UITheme.showError(this, "Select a category first."); return; }
        Category c = categories.get(row);
        if (!UITheme.confirm(this, "Delete category '" + c.getCategoryName() + "'?")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { categoryDAO.deleteCategory(c.getCategoryId()); return null; }
            @Override protected void done() { try { get(); loadCategories(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Delete failed: " + root(ex)); } }
        }; w.execute();
    }

    // ---------- Locations ----------
    private JPanel buildLocationsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        UITheme.styleTable(locTable);
        panel.add(UITheme.scrollPane(locTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton add = UITheme.primaryButton("Add");
        JButton edit = UITheme.secondaryButton("Edit");
        JButton delete = UITheme.dangerButton("Delete");
        refresh.addActionListener(e -> loadLocations());
        add.addActionListener(e -> addLocation());
        edit.addActionListener(e -> editLocation());
        delete.addActionListener(e -> deleteLocation());
        actions.add(refresh); actions.add(add); actions.add(edit); actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadLocations() {
        SwingWorker<List<Location>, Void> w = new SwingWorker<>() {
            @Override protected List<Location> doInBackground() throws Exception { return locationDAO.getAllLocations(); }
            @Override protected void done() {
                try { locations = get(); locModel.setRowCount(0);
                    for (Location l : locations) locModel.addRow(new Object[]{l.getLocationId(), l.getLocationName(), l.getDescription()});
                } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Load locations failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private void addLocation() {
        JTextField name = UITheme.textField(); JTextField desc = UITheme.textField();
        Object[] form = {"Location Name:", name, "Description:", desc};
        if (JOptionPane.showConfirmDialog(this, form, "Add Location", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty()) { UITheme.showError(this, "Location name is required."); return; }
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { locationDAO.addLocation(name.getText(), desc.getText()); return null; }
            @Override protected void done() { try { get(); loadLocations(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Add failed: " + root(ex)); } }
        }; w.execute();
    }

    private void editLocation() {
        int row = locTable.getSelectedRow(); if (row < 0) { UITheme.showError(this, "Select a location first."); return; }
        Location l = locations.get(row);
        JTextField name = UITheme.textField(); name.setText(l.getLocationName());
        JTextField desc = UITheme.textField(); desc.setText(l.getDescription());
        Object[] form = {"Location Name:", name, "Description:", desc};
        if (JOptionPane.showConfirmDialog(this, form, "Edit Location", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { locationDAO.updateLocation(l.getLocationId(), name.getText(), desc.getText()); return null; }
            @Override protected void done() { try { get(); loadLocations(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Update failed: " + root(ex)); } }
        }; w.execute();
    }

    private void deleteLocation() {
        int row = locTable.getSelectedRow(); if (row < 0) { UITheme.showError(this, "Select a location first."); return; }
        Location l = locations.get(row);
        if (!UITheme.confirm(this, "Delete location '" + l.getLocationName() + "'?")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { locationDAO.deleteLocation(l.getLocationId()); return null; }
            @Override protected void done() { try { get(); loadLocations(); } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Delete failed: " + root(ex)); } }
        }; w.execute();
    }

    // ---------- Reports ----------
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        UITheme.styleTable(reportTable);
        panel.add(UITheme.scrollPane(reportTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton markResolved = UITheme.successButton("Mark Resolved");
        JButton markClosed = UITheme.secondaryButton("Mark Closed");
        JButton markOpen = UITheme.primaryButton("Mark Open");
        refresh.addActionListener(e -> loadReports());
        markResolved.addActionListener(e -> updateSelectedReportStatus("Resolved"));
        markClosed.addActionListener(e -> updateSelectedReportStatus("Closed"));
        markOpen.addActionListener(e -> updateSelectedReportStatus("Open"));
        actions.add(refresh); actions.add(markOpen); actions.add(markResolved); actions.add(markClosed);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadReports() {
        SwingWorker<List<Report>, Void> w = new SwingWorker<>() {
            @Override protected List<Report> doInBackground() throws Exception { return reportDAO.getAllReports(); }
            @Override protected void done() {
                try { reports = get(); reportModel.setRowCount(0);
                    for (Report r : reports) {
                        reportModel.addRow(new Object[]{r.getReportId(), r.getItemName(), r.getReportType(), r.getReporterName(),
                                r.getCategoryName(), r.getLocationName(), r.getStatus(),
                                r.getReportDate() == null ? "" : r.getReportDate().toString().replace('T', ' ')});
                    }
                } catch (Exception ex) { UITheme.showError(AdminPanel.this, "Load reports failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private void updateSelectedReportStatus(String status) {
        int row = reportTable.getSelectedRow();
        if (row < 0) { UITheme.showError(this, "Select a report first."); return; }
        Report r = reports.get(row);
        if (!UITheme.confirm(this, "Change report #" + r.getReportId() + " status to " + status + "?")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { reportDAO.updateStatus(r.getReportId(), status); return null; }
            @Override protected void done() {
                try { get(); UITheme.showInfo(AdminPanel.this, "Report status updated."); loadReports(); }
                catch (Exception ex) { UITheme.showError(AdminPanel.this, "Update failed: " + root(ex)); }
            }
        }; w.execute();
    }

    private String root(Exception ex) {
        Throwable t = ex;
        if (t.getCause() != null && t.getCause().getMessage() != null) t = t.getCause();
        return t.getMessage() == null ? "Unknown error" : t.getMessage();
    }
}
