package gui;

import dao.CategoryDAO;
import dao.LocationDAO;
import dao.ReportDAO;
import models.Category;
import models.Location;
import models.Report;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ReportFrame extends JDialog {
    private final User currentUser;
    private final Report existing;
    private final ReportDAO reportDAO = new ReportDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    private final JTextField itemNameField = UITheme.textField();
    private final JTextArea descriptionArea = new JTextArea(5, 20);
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Lost", "Found"});
    private final JComboBox<Category> categoryCombo = new JComboBox<>();
    private final JComboBox<Location> locationCombo = new JComboBox<>();
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Open", "Claimed", "Resolved", "Closed"});
    private boolean saved = false;

    public ReportFrame(Window owner, User currentUser, Report existing) {
        super(owner, existing == null ? "New Report" : "Edit Report", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.existing = existing;
        setSize(560, 620);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.CENTER);
        loadLookups();
    }

    private JPanel buildForm() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        gbc.insets = new Insets(6, 6, 6, 6);

        int y = 0;
        gbc.gridy = y++; card.add(UITheme.title(existing == null ? "Create Report" : "Edit Report"), gbc);
        gbc.gridy = y++; card.add(UITheme.label("Item Name"), gbc);
        gbc.gridy = y++; card.add(itemNameField, gbc);

        gbc.gridy = y++; card.add(UITheme.label("Description"), gbc);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(UITheme.BODY_FONT);
        descriptionArea.setForeground(UITheme.TEXT);
        descriptionArea.setCaretColor(UITheme.TEXT);
        descriptionArea.setBackground(Color.WHITE);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        gbc.gridy = y++; card.add(UITheme.scrollPane(descriptionArea), gbc);

        gbc.gridy = y++; card.add(UITheme.label("Report Type"), gbc);
        gbc.gridy = y++; card.add(typeCombo, gbc);

        gbc.gridy = y++; card.add(UITheme.label("Category"), gbc);
        gbc.gridy = y++; card.add(categoryCombo, gbc);

        gbc.gridy = y++; card.add(UITheme.label("Location"), gbc);
        gbc.gridy = y++; card.add(locationCombo, gbc);

        if (existing != null && (currentUser.isAdmin() || existing.getUserId() == currentUser.getUserId())) {
            gbc.gridy = y++; card.add(UITheme.label("Status"), gbc);
            gbc.gridy = y++; card.add(statusCombo, gbc);
            statusCombo.setSelectedItem(existing.getStatus());
        } else {
            statusCombo.setVisible(false);
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancel = UITheme.secondaryButton("Cancel");
        JButton save = UITheme.primaryButton("Save");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> save());
        actions.add(cancel);
        actions.add(save);

        gbc.gridy = y++; gbc.insets = new Insets(14, 6, 6, 6);
        card.add(actions, gbc);

        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private void loadLookups() {
        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override protected Object[] doInBackground() throws Exception {
                return new Object[]{categoryDAO.getAllCategories(), locationDAO.getAllLocations()};
            }
            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] data = get();
                    List<Category> cats = (List<Category>) data[0];
                    List<Location> locs = (List<Location>) data[1];
                    categoryCombo.removeAllItems();
                    for (Category c : cats) categoryCombo.addItem(c);
                    locationCombo.removeAllItems();
                    for (Location l : locs) locationCombo.addItem(l);

                    if (existing != null) {
                        itemNameField.setText(existing.getItemName());
                        descriptionArea.setText(existing.getDescription());
                        typeCombo.setSelectedItem(existing.getReportType());
                        selectCategory(existing.getCategoryId());
                        selectLocation(existing.getLocationId());
                        statusCombo.setSelectedItem(existing.getStatus());
                    }
                } catch (Exception ex) {
                    UITheme.showError(ReportFrame.this, "Failed to load categories/locations: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void selectCategory(int id) {
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).getCategoryId() == id) { categoryCombo.setSelectedIndex(i); return; }
        }
    }
    private void selectLocation(int id) {
        for (int i = 0; i < locationCombo.getItemCount(); i++) {
            if (locationCombo.getItemAt(i).getLocationId() == id) { locationCombo.setSelectedIndex(i); return; }
        }
    }

    private void save() {
        String itemName = itemNameField.getText().trim();
        String desc = descriptionArea.getText().trim();
        Category cat = (Category) categoryCombo.getSelectedItem();
        Location loc = (Location) locationCombo.getSelectedItem();
        String type = (String) typeCombo.getSelectedItem();

        if (itemName.isEmpty() || desc.isEmpty() || cat == null || loc == null || type == null) {
            UITheme.showError(this, "Please fill in all fields.");
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                if (existing == null) {
                    Report r = new Report();
                    r.setUserId(currentUser.getUserId());
                    r.setCategoryId(cat.getCategoryId());
                    r.setLocationId(loc.getLocationId());
                    r.setItemName(itemName);
                    r.setDescription(desc);
                    r.setReportType(type);
                    reportDAO.createReport(r);
                } else {
                    Report r = new Report();
                    r.setReportId(existing.getReportId());
                    r.setCategoryId(cat.getCategoryId());
                    r.setLocationId(loc.getLocationId());
                    r.setItemName(itemName);
                    r.setDescription(desc);
                    r.setReportType(type);
                    String status = (String) statusCombo.getSelectedItem();
                    r.setStatus(status == null ? existing.getStatus() : status);
                    // if status changed, record history via updateStatus; else updateReport
                    if (!r.getStatus().equalsIgnoreCase(existing.getStatus())) {
                        reportDAO.updateReport(r); // update fields
                        reportDAO.updateStatus(r.getReportId(), r.getStatus()); // logs history
                    } else {
                        reportDAO.updateReport(r);
                    }
                }
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    saved = true;
                    UITheme.showInfo(ReportFrame.this, "Report saved successfully.");
                    dispose();
                } catch (Exception ex) {
                    Throwable t = ex.getCause() != null ? ex.getCause() : ex;
                    UITheme.showError(ReportFrame.this, "Save failed: " + t.getMessage());
                }
            }
        };
        worker.execute();
    }

    public boolean isSaved() { return saved; }
}
