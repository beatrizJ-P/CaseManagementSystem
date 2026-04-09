package ui;

import model.Case;
import model.CaseController;
import model.Note;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AddNoteUI extends JFrame {

    private CaseController caseController;
    private Case existingCase;
    private JTextArea noteContentArea;
    private JPanel notesListPanel;
    private JButton saveButton;
    private JButton cancelButton;

    public AddNoteUI(CaseController caseController, int caseId) {
        this.caseController = caseController;
        this.existingCase = caseController.getCaseDetails(caseId);

        if (existingCase == null) {
            JOptionPane.showMessageDialog(null,
                "Could not load case record. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        initUI();
        loadNotes();
    }

    private void initUI() {
        setTitle("Add Note — " + existingCase.getClientName());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 243, 248));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        // --- Header ---
        JLabel heading = new JLabel("Add Note — Case #" + existingCase.getCaseId()
            + " | " + existingCase.getClientName());
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(new Color(30, 40, 55));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JLabel subheading = new JLabel("Notes are saved with a timestamp and displayed chronologically.");
        subheading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subheading.setForeground(new Color(100, 115, 135));
        subheading.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 243, 248));
        headerPanel.add(heading, BorderLayout.NORTH);
        headerPanel.add(subheading, BorderLayout.SOUTH);

        // --- Input card ---
        JPanel inputCard = new JPanel();
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        inputCard.setBackground(new Color(255, 255, 255));
        inputCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));

        JLabel inputLabel = fieldLabel("New Note");

        noteContentArea = new JTextArea(5, 20);
        noteContentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        noteContentArea.setBackground(new Color(240, 243, 248));
        noteContentArea.setForeground(new Color(50, 65, 85));
        noteContentArea.setCaretColor(new Color(30, 40, 55));
        noteContentArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        noteContentArea.setLineWrap(true);
        noteContentArea.setWrapStyleWord(true);
        JScrollPane noteScroll = new JScrollPane(noteContentArea);
        noteScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        noteScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        saveButton = styledButton("Save Note", new Color(59, 130, 246), Color.WHITE);
        cancelButton = styledButton("Cancel", new Color(225, 230, 240), new Color(80, 95, 115));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(new Color(255, 255, 255));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.add(cancelButton);
        btnRow.add(saveButton);

        inputCard.add(inputLabel);
        inputCard.add(Box.createRigidArea(new Dimension(0, 8)));
        inputCard.add(noteScroll);
        inputCard.add(Box.createRigidArea(new Dimension(0, 16)));
        inputCard.add(btnRow);

        // --- Notes history ---
        JLabel historyLabel = new JLabel("Previous Notes");
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        historyLabel.setForeground(new Color(30, 40, 55));
        historyLabel.setBorder(BorderFactory.createEmptyBorder(24, 0, 12, 0));

        notesListPanel = new JPanel();
        notesListPanel.setLayout(new BoxLayout(notesListPanel, BoxLayout.Y_AXIS));
        notesListPanel.setBackground(new Color(240, 243, 248));

        JScrollPane notesScroll = new JScrollPane(notesListPanel);
        notesScroll.setBorder(BorderFactory.createEmptyBorder());
        notesScroll.getViewport().setBackground(new Color(240, 243, 248));

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(new Color(240, 243, 248));
        historyPanel.add(historyLabel, BorderLayout.NORTH);
        historyPanel.add(notesScroll, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(240, 243, 248));
        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(inputCard, BorderLayout.CENTER);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(historyPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        saveButton.addActionListener(e -> handleSave());
        cancelButton.addActionListener(e -> dispose());
    }

    private void loadNotes() {
        notesListPanel.removeAll();
        List<Note> notes = caseController.getNotesChronologically(existingCase.getCaseId());

        if (notes.isEmpty()) {
            JLabel empty = new JLabel("No notes yet for this case.");
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            empty.setForeground(new Color(150, 165, 185));
            empty.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            notesListPanel.add(empty);
        } else {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
            for (Note note : notes) {
                notesListPanel.add(noteCard(note, fmt));
                notesListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        notesListPanel.revalidate();
        notesListPanel.repaint();
    }

    private JPanel noteCard(Note note, DateTimeFormatter fmt) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(255, 255, 255));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel timestamp = new JLabel(note.getTimestamp().format(fmt));
        timestamp.setFont(new Font("Segoe UI", Font.BOLD, 11));
        timestamp.setForeground(new Color(100, 115, 135));

        JTextArea content = new JTextArea(note.getContent());
        content.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        content.setForeground(new Color(30, 40, 55));
        content.setBackground(new Color(255, 255, 255));
        content.setEditable(false);
        content.setLineWrap(true);
        content.setWrapStyleWord(true);
        content.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        card.add(timestamp, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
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
        btn.setPreferredSize(new Dimension(120, 40));
        return btn;
    }

    private void handleSave() {
        String content = noteContentArea.getText().trim();

        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter note content before saving.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            noteContentArea.requestFocus();
            return;
        }

        boolean success = caseController.addNoteToCase(existingCase.getCaseId(), content);

        if (success) {
            JOptionPane.showMessageDialog(this,
                "Summary added successfully.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            noteContentArea.setText("");
            loadNotes();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to save note. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}