package ui;

import model.Case;
import model.CaseController;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;

public class EditCaseUI extends JFrame {

    private CaseController caseController;
    private Case existingCase;

    private JTextField clientNameField;
    private JTextField caseTypeField;
    private JTextArea descriptionArea;
    private JTextField hearingDateField;
    private JButton saveButton;
    private JButton cancelButton;

    public EditCaseUI(CaseController caseController, int caseId) {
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
        "This case has been resolved and cannot be edited.",
        "Case Resolved", JOptionPane.WARNING_MESSAGE);
    dispose();
    return;
}

        initUI();
    }

    private void initUI() {
        setTitle("Edit Case — " + existingCase.getClientName());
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
        card.setPreferredSize(new Dimension(520, 580));
        card.setMaximumSize(new Dimension(520, 580));

        JLabel heading = new JLabel("Edit Case Record");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(30, 40, 55));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel caseIdLabel = new JLabel("Case ID: " + existingCase.getCaseId());
        caseIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        caseIdLabel.setForeground(new Color(100, 115, 135));
        caseIdLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 218, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        clientNameField = styledField();
        clientNameField.setText(existingCase.getClientName());

        caseTypeField = styledField();
        caseTypeField.setText(existingCase.getCaseType());

        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionArea.setBackground(new Color(240, 243, 248));
        descriptionArea.setCaretColor(new Color(30, 40, 55));
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setText(existingCase.getDescription() != null
            ? existingCase.getDescription() : "");
        descriptionArea.setForeground(new Color(50, 65, 85));

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        hearingDateField = styledField();
        hearingDateField.setText(existingCase.getHearingDate() != null
            ? existingCase.getHearingDate().toString() : "");

        saveButton = styledButton("Save Changes", new Color(59, 130, 246), Color.WHITE);
        cancelButton = styledButton("Cancel", new Color(225, 230, 240), new Color(80, 95, 115));

        card.add(heading);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(caseIdLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(fieldLabel("Client Name"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(clientNameField);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(fieldLabel("Case Type"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(caseTypeField);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(fieldLabel("Description"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(descScroll);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(fieldLabel("Hearing Date (YYYY-MM-DD)"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(hearingDateField);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(saveButton);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(cancelButton);

        mainPanel.add(card);
        setContentPane(mainPanel);

        saveButton.addActionListener(e -> handleSave());
        cancelButton.addActionListener(e -> dispose());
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
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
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

    private void handleSave() {
        String clientName = clientNameField.getText().trim();
        String caseType = caseTypeField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = hearingDateField.getText().trim();

        if (clientName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Client Name is required.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            clientNameField.requestFocus();
            return;
        }

        if (!clientName.matches("[a-zA-Z ]{2,}")) {
            JOptionPane.showMessageDialog(this,
                "Client Name must contain letters only and be at least 2 characters.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            clientNameField.requestFocus();
            return;
        }

        if (caseType.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Case Type is required.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            caseTypeField.requestFocus();
            return;
        }

        if (!caseType.matches("[a-zA-Z ]{2,}")) {
            JOptionPane.showMessageDialog(this,
                "Case Type must contain letters only and be at least 2 characters.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            caseTypeField.requestFocus();
            return;
        }

        LocalDate hearingDate = null;
        if (!dateText.isEmpty()) {
            try {
                hearingDate = LocalDate.parse(dateText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                hearingDateField.requestFocus();
                return;
            }
        }

        boolean success = caseController.editCase(
            existingCase.getCaseId(), clientName, caseType, description, hearingDate);

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Case record updated successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to update case. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}