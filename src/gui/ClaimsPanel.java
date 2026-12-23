package gui;

import dao.ClaimDAO;
import models.Claim;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimsPanel extends JPanel {
    private final User currentUser;
    private final ClaimDAO claimDAO = new ClaimDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Claim ID", "Report ID", "Item", "Type", "Claimant", "Claim Date", "Status", "Description"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Claim> currentClaims = new ArrayList<>();

    public ClaimsPanel(User currentUser) {
        this.currentUser = currentUser;
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = UITheme.title("Claims");
        JLabel sub = UITheme.subtitle(currentUser.isAdmin()
                ? "Review ownership claims and approve or reject them."
                : "Track claims you submitted and claims made on your reports.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(sub);
        header.add(titleBox, BorderLayout.WEST);

        JButton refreshBtn = UITheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(refreshBtn);
        header.add(right, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(7).setPreferredWidth(260);
        card.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton viewBtn = UITheme.secondaryButton("View Details");
        viewBtn.addActionListener(e -> viewDetails());
        actions.add(viewBtn);

        JButton approveBtn = UITheme.successButton("Accept Claim");
        JButton rejectBtn = UITheme.dangerButton("Reject Claim");
        approveBtn.addActionListener(e -> approveSelected());
        rejectBtn.addActionListener(e -> rejectSelected());
        actions.add(approveBtn);
        actions.add(rejectBtn);

        card.add(actions, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Claim>, Void> worker = new SwingWorker<>() {
            @Override protected List<Claim> doInBackground() throws Exception {
                return currentUser.isAdmin() ? claimDAO.getAllClaims() : claimDAO.getClaimsRelevantToUser(currentUser.getUserId());
            }
            @Override protected void done() {
                try {
                    currentClaims = get();
                    model.setRowCount(0);
                    for (Claim c : currentClaims) {
                        model.addRow(new Object[]{
                                c.getClaimId(), c.getReportId(), c.getItemName(), c.getReportType(),
                                c.getClaimantName(),
                                c.getClaimDate() == null ? "" : c.getClaimDate().toString().replace('T', ' '),
                                c.getClaimStatus(), c.getClaimDescription()
                        });
                    }
                } catch (Exception ex) {
                    UITheme.showError(ClaimsPanel.this, "Failed to load claims: " + root(ex));
                }
            }
        };
        worker.execute();
    }

    private Claim getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { UITheme.showError(this, "Please select a claim first."); return null; }
        return currentClaims.get(row);
    }

    private void viewDetails() {
        Claim c = getSelected();
        if (c == null) return;
        String msg = "Claim ID: " + c.getClaimId() +
                "\nReport ID: " + c.getReportId() +
                "\nItem: " + c.getItemName() +
                "\nReport Type: " + c.getReportType() +
                "\nReport Status: " + c.getReportStatus() +
                "\nClaimant: " + c.getClaimantName() + " (" + c.getClaimantEmail() + ")" +
                "\nClaim Date: " + (c.getClaimDate() == null ? "" : c.getClaimDate().toString().replace('T', ' ')) +
                "\nClaim Status: " + c.getClaimStatus() +
                "\n\nDescription:\n" + c.getClaimDescription();
        JTextArea area = new JTextArea(msg, 12, 45);
        area.setLineWrap(true); area.setWrapStyleWord(true); area.setEditable(false); area.setFont(UITheme.BODY_FONT);
        JOptionPane.showMessageDialog(this, UITheme.scrollPane(area), "Claim Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void approveSelected() {
        Claim c = getSelected();
        if (c == null) return;
        if (!currentUser.isAdmin() && c.getReportOwnerId() != currentUser.getUserId()) {
            UITheme.showError(this, "Only the report owner (finder/poster) or an admin can accept this claim.");
            return;
        }
        if (!UITheme.confirm(this, "Accept claim #" + c.getClaimId() + " for report '" + c.getItemName() + "'?\nThis will mark the report as Claimed and reject other pending claims.")) return;
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { claimDAO.approveClaim(c.getClaimId(), currentUser.getUserId(), currentUser.isAdmin()); return null; }
            @Override protected void done() {
                try { get(); UITheme.showInfo(ClaimsPanel.this, "Claim accepted. Report status updated."); refresh(); }
                catch (Exception ex) { UITheme.showError(ClaimsPanel.this, "Accept failed: " + root(ex)); }
            }
        };
        worker.execute();
    }

    private void rejectSelected() {
        Claim c = getSelected();
        if (c == null) return;
        if (!currentUser.isAdmin() && c.getReportOwnerId() != currentUser.getUserId()) {
            UITheme.showError(this, "Only the report owner (finder/poster) or an admin can reject this claim.");
            return;
        }
        if (!UITheme.confirm(this, "Reject claim #" + c.getClaimId() + "?")) return;
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { claimDAO.rejectClaim(c.getClaimId(), currentUser.getUserId(), currentUser.isAdmin()); return null; }
            @Override protected void done() {
                try { get(); UITheme.showInfo(ClaimsPanel.this, "Claim rejected."); refresh(); }
                catch (Exception ex) { UITheme.showError(ClaimsPanel.this, "Reject failed: " + root(ex)); }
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
