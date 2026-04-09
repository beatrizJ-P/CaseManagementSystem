package ui;

import model.Case;
import model.CaseController;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class ResolveCaseUI extends JFrame {

    private CaseController caseController;
    private Case existingCase;
    private JTextArea resolutionSummaryArea;
    private JButton confirmButton;
    private JButton cancelButton;

    public ResolveCaseUI(CaseController caseController, int caseId) {
        this.caseController = caseController;
        this.existingCase = caseController.getCaseDetails(caseId);

        if (existingCase == null) {
            JOptionPane.showMessageDialog(null,
                "Could not load case record. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        if ("Resolved".equals(existingCase.getStatus())) {
            JOptionPane.showMessageDialog(null,
                "This case is already resolved.",
                "Already Resolved", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }

        initUI();
    }

    private void initUI() {
        setTitle("Resolve Case — " + existingCase.getClientName());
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
        card.setPreferredSize(new Dimension(520, 480));
        card.setMaximumSize(new Dimension(520, 480));

        JLabel heading = new JLabel("Resolve Case Record");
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
            "This will change the case status from Active to Resolved.");
        warningLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        warningLabel.setForeground(new Color(200, 80, 80));
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        resolutionSummaryArea = new JTextArea(6, 20);
        resolutionSummaryArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resolutionSummaryArea.setBackground(new Color(240, 243, 248));
        resolutionSummaryArea.setForeground(new Color(50, 65, 85));
        resolutionSummaryArea.setCaretColor(new Color(30, 40, 55));
        resolutionSummaryArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        resolutionSummaryArea.setLineWrap(true);
        resolutionSummaryArea.setWrapStyleWord(true);
        JScrollPane summaryScroll = new JScrollPane(resolutionSummaryArea);
        summaryScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        summaryScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        summaryScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        confirmButton = styledButton("Mark as Resolved", new Color(59, 130, 246), Color.WHITE);
        cancelButton = styledButton("Cancel", new Color(225, 230, 240), new Color(80, 95, 115));

        card.add(heading);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(caseIdLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(warningLabel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(fieldLabel("Resolution Summary"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(summaryScroll);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(confirmButton);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(cancelButton);

        mainPanel.add(card);
        setContentPane(mainPanel);

        confirmButton.addActionListener(e -> handleResolve());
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

    private void handleResolve() {
        String summary = resolutionSummaryArea.getText().trim();

        if (summary.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a resolution summary before confirming.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            resolutionSummaryArea.requestFocus();
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to mark this case as Resolved?\nThis action cannot be undone.",
            "Confirm Resolution",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean success = caseController.resolveCase(existingCase.getCaseId(), summary);

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Case successfully resolved and archived.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to resolve case. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}