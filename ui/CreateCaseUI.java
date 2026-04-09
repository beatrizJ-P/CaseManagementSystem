package ui;

import javax.swing.*;
import javax.swing.border.*;

import model.CaseController;

import java.awt.*;
import java.time.LocalDate;

public class CreateCaseUI extends JFrame {

    private CaseController caseController;
    private JTextField clientNameField;
    private JTextField caseTypeField;
    private JTextArea descriptionArea;
    private JTextField hearingDateField;
    private JButton submitButton;
    private JButton cancelButton;

    public CreateCaseUI(CaseController caseController) {
        this.caseController = caseController;
        initUI();
    }

    private void initUI() {
        setTitle("Create New Case");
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
        card.setPreferredSize(new Dimension(520, 560));
        card.setMaximumSize(new Dimension(520, 560));

        JLabel heading = new JLabel("Create New Case");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(30, 40, 55));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 218, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        clientNameField = styledField();
        caseTypeField = styledField();

        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionArea.setBackground(new Color(240, 243, 248));
        descriptionArea.setForeground(new Color(50, 65, 85));
        descriptionArea.setCaretColor(new Color(30, 40, 55));
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        hearingDateField = styledField();
        hearingDateField.setText("YYYY-MM-DD");
        hearingDateField.setForeground(new Color(100, 115, 135));
        hearingDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (hearingDateField.getText().equals("YYYY-MM-DD")) {
                    hearingDateField.setText("");
                    hearingDateField.setForeground(new Color(50, 65, 85));
                }
            }
        });

        submitButton = styledButton("Submit", new Color(59, 130, 246), Color.WHITE);
        cancelButton = styledButton("Cancel", new Color(225, 230, 240), new Color(80, 95, 115));

        card.add(heading);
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
        card.add(fieldLabel("Hearing Date"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(hearingDateField);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(submitButton);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(cancelButton);

        mainPanel.add(card);
        setContentPane(mainPanel);

        submitButton.addActionListener(e -> handleSubmit());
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

    private void handleSubmit() {
        String clientName = clientNameField.getText().trim();
        String caseType = caseTypeField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = hearingDateField.getText().trim();

        if (clientName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Client Name is required.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            clientNameField.requestFocus();
            return;
        }

        if (!clientName.matches("[a-zA-Z ]{2,}")) {
            JOptionPane.showMessageDialog(this,
                "Client Name must contain letters only and be at least 2 characters.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            clientNameField.requestFocus();
            return;
        }

        if (caseType.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Case Type is required.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            caseTypeField.requestFocus();
            return;
        }

        if (!caseType.matches("[a-zA-Z ]{2,}")) {
            JOptionPane.showMessageDialog(this,
                "Case Type must contain letters only and be at least 2 characters.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            caseTypeField.requestFocus();
            return;
        }

        LocalDate hearingDate = null;
        if (!dateText.isEmpty() && !dateText.equals("YYYY-MM-DD")) {
            try {
                hearingDate = LocalDate.parse(dateText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
                hearingDateField.requestFocus();
                return;
            }
        }

        int caseId = caseController.createCase(clientName, caseType, description, hearingDate);

        if (caseId != -1) {
            JOptionPane.showMessageDialog(this,
                "Case record has been successfully added.\nCase ID: " + caseId,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to create case. Please try again.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}