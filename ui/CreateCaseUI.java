package ui;

import controller.CaseController;
import javax.swing.*;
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
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        clientNameField = new JTextField();
        caseTypeField = new JTextField();
        descriptionArea = new JTextArea(3, 20);
        hearingDateField = new JTextField("YYYY-MM-DD");

        formPanel.add(new JLabel("Client Name:"));
        formPanel.add(clientNameField);
        formPanel.add(new JLabel("Case Type:"));
        formPanel.add(caseTypeField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionArea));
        formPanel.add(new JLabel("Hearing Date:"));
        formPanel.add(hearingDateField);

        submitButton = new JButton("Submit");
        cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> handleSubmit());
        cancelButton.addActionListener(e -> dispose());
    }

    private void handleSubmit() {
        String clientName = clientNameField.getText().trim();
        String caseType = caseTypeField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = hearingDateField.getText().trim();

        LocalDate hearingDate = null;
        if (!dateText.isEmpty() && !dateText.equals("YYYY-MM-DD")) {
            try {
                hearingDate = LocalDate.parse(dateText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use YYYY-MM-DD.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        boolean success = caseController.createCase(
            clientName, caseType, description, hearingDate
        );

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Case created successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to create case. Please fill in all required fields.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}