package ui;

import model.Case;
import model.CaseController;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class CaseSearchUI extends JFrame {

    private JTextField clientNameField;
    private JButton searchButton;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private CaseController caseController;

    public CaseSearchUI(CaseController controller) {
        this.caseController = controller;
        setTitle("Search Cases");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 243, 248));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

        JLabel heading = new JLabel("Search Cases");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(new Color(30, 40, 55));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JLabel subheading = new JLabel("Search by client name to find existing case records. Double-click a row to edit.");
        subheading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subheading.setForeground(new Color(100, 115, 135));
        subheading.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(new Color(240, 243, 248));
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        clientNameField = new JTextField();
        clientNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clientNameField.setBackground(new Color(255, 255, 255));
        clientNameField.setForeground(new Color(160, 170, 185));
        clientNameField.setCaretColor(new Color(30, 40, 55));
        clientNameField.setText("Enter client name...");
        clientNameField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        clientNameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (clientNameField.getText().equals("Enter client name...")) {
                    clientNameField.setText("");
                    clientNameField.setForeground(new Color(50, 65, 85));
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (clientNameField.getText().isEmpty()) {
                    clientNameField.setText("Enter client name...");
                    clientNameField.setForeground(new Color(160, 170, 185));
                }
            }
        });

        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchButton.setBackground(new Color(59, 130, 246));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchButton.setPreferredSize(new Dimension(110, 44));

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        backButton.setBackground(new Color(225, 230, 240));
        backButton.setForeground(new Color(80, 95, 115));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(90, 44));

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setBackground(new Color(240, 243, 248));
        btnGroup.add(backButton);
        btnGroup.add(searchButton);

        searchBar.add(clientNameField, BorderLayout.CENTER);
        searchBar.add(btnGroup, BorderLayout.EAST);

        String[] columns = {"Case ID", "Client Name", "Case Type", "Description", "Hearing Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        resultsTable = new JTable(tableModel) {
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0
                        ? new Color(255, 255, 255)
                        : new Color(247, 249, 252));
                }
                return c;
            }
        };

        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultsTable.setForeground(new Color(50, 65, 85));
        resultsTable.setRowHeight(44);
        resultsTable.setGridColor(new Color(230, 235, 242));
        resultsTable.setSelectionBackground(new Color(59, 130, 246));
        resultsTable.setSelectionForeground(Color.WHITE);
        resultsTable.setShowVerticalLines(true);
        resultsTable.setShowHorizontalLines(true);
        resultsTable.setIntercellSpacing(new Dimension(0, 0));
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        resultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                 int row = resultsTable.getSelectedRow();
                    if (row != -1) {
                         int caseId = (int) tableModel.getValueAt(row, 0);
                         EditCaseUI editUI = new EditCaseUI(caseController, caseId);
                            if (editUI.isDisplayable()) {
                                editUI.addWindowListener(new java.awt.event.WindowAdapter() {
                                  public void windowClosed(java.awt.event.WindowEvent e) {
                                  searchCases();
                        }
                    });
                    editUI.setVisible(true);
                }
            }
        }
    }
});
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(400);
        resultsTable.getColumnModel().getColumn(4).setPreferredWidth(150);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return this;
            }
        };

        DefaultTableCellRenderer centeredRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return this;
            }
        };

        resultsTable.getColumnModel().getColumn(0).setCellRenderer(centeredRenderer);
        resultsTable.getColumnModel().getColumn(1).setCellRenderer(cellRenderer);
        resultsTable.getColumnModel().getColumn(2).setCellRenderer(cellRenderer);
        resultsTable.getColumnModel().getColumn(3).setCellRenderer(cellRenderer);
        resultsTable.getColumnModel().getColumn(4).setCellRenderer(centeredRenderer);

        JTableHeader header = resultsTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(235, 239, 246));
        header.setForeground(new Color(80, 95, 115));
        header.setPreferredSize(new Dimension(header.getWidth(), 46));
        header.setBorder(new MatteBorder(1, 0, 1, 0, new Color(210, 218, 230)));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, col);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBackground(new Color(235, 239, 246));
                setForeground(new Color(80, 95, 115));
                setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 0, 1, new Color(210, 218, 230)),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)
                ));
                return this;
            }
        };
        for (int i = 0; i < columns.length; i++) {
            resultsTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        scrollPane.getViewport().setBackground(new Color(255, 255, 255));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 243, 248));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(subheading, BorderLayout.CENTER);
        topPanel.add(searchBar, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);

        searchButton.addActionListener(e -> searchCases());
        backButton.addActionListener(e -> dispose());
        clientNameField.addActionListener(e -> searchCases());
    }

    private void searchCases() {
        String clientName = clientNameField.getText().trim();
        if (clientName.isEmpty() || clientName.equals("Enter client name...")) {
            JOptionPane.showMessageDialog(this, "Please enter a client name to search.");
            return;
        }
        List<Case> results = caseController.searchCases(clientName);
        tableModel.setRowCount(0);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No cases found for \"" + clientName + "\".");
            return;
        }
        for (Case c : results) {
            tableModel.addRow(new Object[]{
                c.getCaseId(),
                c.getClientName(),
                c.getCaseType(),
                c.getDescription(),
                c.getHearingDate() != null ? c.getHearingDate().toString() : "N/A"
            });
        }
    }
}