package ui;

import model.Case;
import model.CaseController;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RemoveCaseUI extends JFrame {

    private CaseController caseController;
    private Case existingCase;
    private JTextArea reasonArea;
    private JButton confirmButton;
    private JButton cancelButton;

    public RemoveCaseUI(CaseController caseController, int caseId) {
        this.caseController = caseController;
        this.existingCase = caseController.getCaseDetails(caseId);

        if (existingCase == null) {
            JOptionPane.showMessageDialog(null,
                "Could not load case record. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        if (!"Resolved".equals(existingCase.getStatus())) {
            JOptionPane.showMessageDialog(null,
                "Cannot archive case with Active status.\nPlease resolve the case first.",
                "Cannot Archive", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        initUI();
    }

    private void initUI() {
        setTitle("Archive Case — " + existingCase.getClientName());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 243, 248));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 255, 255));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(520, 460));
        card.setMaximumSize(new Dimension(520, 460));

        JLabel heading = new JLabel("Archive Case Record");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(30, 40, 55));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel caseIdLabel = new JLabel("Case ID: " + existingCase.getCaseId()
            + "  |  Client: " + existingCase.getClientName()
            + "  |  Type: " + existingCase.getCaseType());
        caseIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        caseIdLabel.setForeground(new Color(100, 115, 135));
        caseIdLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 218, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel warningLabel = new JLabel(
            "This case will be archived and removed from active views.");
        warningLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        warningLabel.setForeground(new Color(200, 80, 80));
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        reasonArea = new JTextArea(5, 20);
        reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reasonArea.setBackground(new Color(240, 243, 248));
        reasonArea.setForeground(new Color(50, 65, 85));
        reasonArea.setCaretColor(new Color(30, 40, 55));
        reasonArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        reasonScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        reasonScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        confirmButton = styledButton("Confirm Archive", new Color(200, 80, 80), Color.WHITE);
        cancelButton = styledButton("Cancel", new Color(225, 230, 240), new Color(80, 95, 115));

        card.add(heading);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(caseIdLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(warningLabel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(fieldLabel("Reason for Archiving"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(reasonScroll);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(confirmButton);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(cancelButton);

        mainPanel.add(card);
        setContentPane(mainPanel);

        confirmButton.addActionListener(e -> handleArchive());
        cancelButton.addActionListener(e -> dispose());
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(100, 115, 135));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void handleArchive() {
        String reason = reasonArea.getText().trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a reason for archiving this case.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            reasonArea.requestFocus();
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to archive this case?\nThis action cannot be undone.",
            "Confirm Archive",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean success = caseController.archiveCase(existingCase.getCaseId(), reason);

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Case record has been archived.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to archive case. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}