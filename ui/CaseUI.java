package ui;

import model.Case;
import model.CaseController;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class CaseUI extends JFrame {

    private CaseController caseController;
    private JTable casesTable;
    private DefaultTableModel tableModel;
    private JPanel detailPanel;
    private JPanel notificationPanel;
    private JButton editButton;
    private JButton resolveButton;
    private JButton archiveButton;
    private JButton addNoteButton;
    private int selectedCaseId = -1;

    public CaseUI(CaseController controller) {
        this.caseController = controller;
        setTitle("Case Records Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadAllCases();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 243, 248));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(240, 243, 248));
        topBar.setBorder(BorderFactory.createEmptyBorder(40, 60, 20, 60));

        JLabel heading = new JLabel("Case Records");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(new Color(30, 40, 55));

        JLabel subheading = new JLabel("Click a row to view details. Double-click to edit.");
        subheading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subheading.setForeground(new Color(100, 115, 135));

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setBackground(new Color(240, 243, 248));
        headingPanel.add(heading);
        headingPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        headingPanel.add(subheading);

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        backButton.setBackground(new Color(225, 230, 240));
        backButton.setForeground(new Color(80, 95, 115));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(90, 40));
        backButton.addActionListener(e -> dispose());

        topBar.add(headingPanel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        legendPanel.setBackground(new Color(240, 243, 248));
        legendPanel.setBorder(BorderFactory.createEmptyBorder(0, 60, 10, 60));
        legendPanel.add(legendItem(new Color(255, 243, 205), "Hearing within 7 days"));
        legendPanel.add(legendItem(new Color(255, 220, 220), "Overdue hearing"));
        legendPanel.add(legendItem(new Color(220, 240, 220), "Resolved"));

        notificationPanel = new JPanel();
        notificationPanel.setLayout(new BoxLayout(notificationPanel, BoxLayout.Y_AXIS));
        notificationPanel.setBackground(new Color(255, 243, 205));
        notificationPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 4, 0, 0, new Color(245, 158, 11)),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        notificationPanel.setVisible(false);

        JPanel notificationWrapper = new JPanel(new BorderLayout());
        notificationWrapper.setBackground(new Color(240, 243, 248));
        notificationWrapper.setBorder(BorderFactory.createEmptyBorder(0, 60, 10, 60));
        notificationWrapper.add(notificationPanel, BorderLayout.CENTER);

        String[] columns = {"Case ID", "Client Name", "Case Type", "Description", "Hearing Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        casesTable = new JTable(tableModel) {
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String status = (String) tableModel.getValueAt(row, 5);
                    String hearingStr = (String) tableModel.getValueAt(row, 4);
                    Color bg;
                    if ("Resolved".equals(status)) {
                        bg = new Color(220, 240, 220);
                    } else if (!"N/A".equals(hearingStr)) {
                        try {
                            LocalDate hearing = LocalDate.parse(hearingStr);
                            LocalDate today = LocalDate.now();
                            if (hearing.isBefore(today)) {
                                bg = new Color(255, 220, 220);
                            } else if (!hearing.isAfter(today.plusDays(7))) {
                                bg = new Color(255, 243, 205);
                            } else {
                                bg = row % 2 == 0 ? new Color(255, 255, 255) : new Color(247, 249, 252);
                            }
                        } catch (Exception ex) {
                            bg = row % 2 == 0 ? new Color(255, 255, 255) : new Color(247, 249, 252);
                        }
                    } else {
                        bg = row % 2 == 0 ? new Color(255, 255, 255) : new Color(247, 249, 252);
                    }
                    c.setBackground(bg);
                    if (c instanceof JComponent) {
                        ((JComponent) c).setBorder(BorderFactory.createMatteBorder(
                            0, 0, 1, 1, new Color(210, 218, 230)));
                    }
                }
                return c;
            }
        };

        casesTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        casesTable.setForeground(new Color(50, 65, 85));
        casesTable.setRowHeight(44);
        casesTable.setGridColor(new Color(210, 218, 230));
        casesTable.setSelectionBackground(new Color(59, 130, 246));
        casesTable.setSelectionForeground(Color.WHITE);
        casesTable.setShowVerticalLines(true);
        casesTable.setShowHorizontalLines(true);
        casesTable.setIntercellSpacing(new Dimension(0, 0));
        casesTable.setFillsViewportHeight(true);
        casesTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        casesTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        casesTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        casesTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        casesTable.getColumnModel().getColumn(3).setPreferredWidth(380);
        casesTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        casesTable.getColumnModel().getColumn(5).setPreferredWidth(100);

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

        casesTable.getColumnModel().getColumn(0).setCellRenderer(centeredRenderer);
        casesTable.getColumnModel().getColumn(1).setCellRenderer(cellRenderer);
        casesTable.getColumnModel().getColumn(2).setCellRenderer(cellRenderer);
        casesTable.getColumnModel().getColumn(3).setCellRenderer(cellRenderer);
        casesTable.getColumnModel().getColumn(4).setCellRenderer(centeredRenderer);
        casesTable.getColumnModel().getColumn(5).setCellRenderer(centeredRenderer);

        JTableHeader header = casesTable.getTableHeader();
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
            casesTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        JScrollPane tableScroll = new JScrollPane(casesTable);
        tableScroll.setBorder(new LineBorder(new Color(210, 218, 230), 1, true));
        tableScroll.getViewport().setBackground(new Color(255, 255, 255));

        detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setBackground(new Color(255, 255, 255));
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 218, 230), 1, true),
            BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));
        detailPanel.setPreferredSize(new Dimension(0, 180));

        JLabel placeholder = new JLabel("Select a case above to view its details.");
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        placeholder.setForeground(new Color(150, 165, 185));
        placeholder.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailPanel.add(placeholder);

        editButton = new JButton("Edit Case");
        editButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editButton.setBackground(new Color(59, 130, 246));
        editButton.setForeground(Color.WHITE);
        editButton.setFocusPainted(false);
        editButton.setBorderPainted(false);
        editButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editButton.setEnabled(false);
        editButton.setPreferredSize(new Dimension(120, 40));
        editButton.addActionListener(e -> {
            if (selectedCaseId != -1) {
                EditCaseUI editUI = new EditCaseUI(caseController, selectedCaseId);
                editUI.addWindowListener(new java.awt.event.WindowAdapter() {
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        loadAllCases();
                    }
                });
                editUI.setVisible(true);
                editUI.toFront();
            }
        });

        resolveButton = new JButton("Mark as Resolved");
        resolveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        resolveButton.setBackground(new Color(34, 197, 94));
        resolveButton.setForeground(Color.WHITE);
        resolveButton.setFocusPainted(false);
        resolveButton.setBorderPainted(false);
        resolveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resolveButton.setEnabled(false);
        resolveButton.setPreferredSize(new Dimension(160, 40));
        resolveButton.addActionListener(e -> {
            if (selectedCaseId != -1) {
                ResolveCaseUI resolveUI = new ResolveCaseUI(caseController, selectedCaseId);
                resolveUI.addWindowListener(new java.awt.event.WindowAdapter() {
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        loadAllCases();
                    }
                });
                resolveUI.setVisible(true);
                resolveUI.toFront();
            }
        });

        archiveButton = new JButton("Archive Case");
        archiveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        archiveButton.setBackground(new Color(200, 80, 80));
        archiveButton.setForeground(Color.WHITE);
        archiveButton.setFocusPainted(false);
        archiveButton.setBorderPainted(false);
        archiveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        archiveButton.setEnabled(false);
        archiveButton.setPreferredSize(new Dimension(140, 40));
        archiveButton.addActionListener(e -> {
            if (selectedCaseId != -1) {
                RemoveCaseUI removeUI = new RemoveCaseUI(caseController, selectedCaseId);
                removeUI.addWindowListener(new java.awt.event.WindowAdapter() {
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        loadAllCases();
                    }
                });
                removeUI.setVisible(true);
                removeUI.toFront();
            }
        });

        addNoteButton = new JButton("Add Note");
        addNoteButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addNoteButton.setBackground(new Color(100, 116, 139));
        addNoteButton.setForeground(Color.WHITE);
        addNoteButton.setFocusPainted(false);
        addNoteButton.setBorderPainted(false);
        addNoteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addNoteButton.setEnabled(false);
        addNoteButton.setPreferredSize(new Dimension(120, 40));
        addNoteButton.addActionListener(e -> {
            if (selectedCaseId != -1) {
                AddNoteUI addNoteUI = new AddNoteUI(caseController, selectedCaseId);
                addNoteUI.setVisible(true);
                addNoteUI.toFront();
            }
        });

        JPanel detailWrapper = new JPanel(new BorderLayout());
        detailWrapper.setBackground(new Color(240, 243, 248));
        detailWrapper.setBorder(BorderFactory.createEmptyBorder(16, 60, 40, 60));
        detailWrapper.add(detailPanel, BorderLayout.CENTER);

        JPanel actionBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionBtnPanel.setBackground(new Color(240, 243, 248));
        actionBtnPanel.add(archiveButton);
        actionBtnPanel.add(resolveButton);
        actionBtnPanel.add(addNoteButton);
        actionBtnPanel.add(editButton);
        detailWrapper.add(actionBtnPanel, BorderLayout.SOUTH);

        casesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = casesTable.getSelectedRow();
                if (row != -1) {
                    selectedCaseId = (int) tableModel.getValueAt(row, 0);
                    String status = (String) tableModel.getValueAt(row, 5);
                    showCaseDetails(selectedCaseId);
                    boolean isActive = "Active".equals(status);
                    boolean isResolved = "Resolved".equals(status);
                    editButton.setEnabled(isActive);
                    resolveButton.setEnabled(isActive);
                    addNoteButton.setEnabled(isActive);
                    archiveButton.setEnabled(isResolved);
                }
            }
        });

        casesTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = casesTable.getSelectedRow();
                    if (row != -1) {
                        String status = (String) tableModel.getValueAt(row, 5);
                        if (!"Active".equals(status)) return;
                        selectedCaseId = (int) tableModel.getValueAt(row, 0);
                        EditCaseUI editUI = new EditCaseUI(caseController, selectedCaseId);
                        editUI.addWindowListener(new java.awt.event.WindowAdapter() {
                            public void windowClosed(java.awt.event.WindowEvent e) {
                                loadAllCases();
                            }
                        });
                        editUI.setVisible(true);
                        editUI.toFront();
                    }
                }
            }
        });

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(new Color(240, 243, 248));
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 60, 16, 60));
        tableWrapper.add(tableScroll, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(new Color(240, 243, 248));
        topSection.add(topBar, BorderLayout.NORTH);
        topSection.add(legendPanel, BorderLayout.CENTER);
        topSection.add(notificationWrapper, BorderLayout.SOUTH);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(tableWrapper, BorderLayout.CENTER);
        mainPanel.add(detailWrapper, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void loadAllCases() {
        selectedCaseId = -1;
        detailPanel.removeAll();
        JLabel placeholder = new JLabel("Select a case above to view its details.");
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        placeholder.setForeground(new Color(150, 165, 185));
        placeholder.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailPanel.add(placeholder);
        detailPanel.revalidate();
        detailPanel.repaint();
        editButton.setEnabled(false);
        resolveButton.setEnabled(false);
        addNoteButton.setEnabled(false);
        archiveButton.setEnabled(false);

        tableModel.setRowCount(0);
        List<Case> cases = caseController.getAllCases();
        if (cases.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No case records found in the database.",
                "No Cases", JOptionPane.INFORMATION_MESSAGE);
            loadNotifications();
            return;
        }
        for (Case c : cases) {
            String hearingStr = c.getHearingDate() != null
                ? c.getHearingDate().toString() : "N/A";
            tableModel.addRow(new Object[]{
                c.getCaseId(),
                c.getClientName(),
                c.getCaseType(),
                c.getDescription(),
                hearingStr,
                c.getStatus()
            });
        }
        loadNotifications();
    }

    private void loadNotifications() {
        List<Case> upcoming = caseController.getUpcomingHearings();
        notificationPanel.removeAll();

        if (upcoming.isEmpty()) {
            notificationPanel.setVisible(false);
            notificationPanel.revalidate();
            notificationPanel.repaint();
            return;
        }

        JLabel title = new JLabel("Upcoming Hearings — Next 7 Days");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(new Color(120, 80, 0));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        notificationPanel.add(title);
        notificationPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        for (Case c : upcoming) {
            JLabel entry = new JLabel("  Case #" + c.getCaseId()
                + " — " + c.getClientName()
                + " | " + c.getCaseType()
                + " | Hearing: " + c.getHearingDate().toString());
            entry.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            entry.setForeground(new Color(100, 65, 0));
            entry.setAlignmentX(Component.LEFT_ALIGNMENT);
            notificationPanel.add(entry);
            notificationPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        }

        notificationPanel.setVisible(true);
        notificationPanel.revalidate();
        notificationPanel.repaint();
    }

    private void showCaseDetails(int caseId) {
        Case c = caseController.getCaseDetails(caseId);
        if (c == null) return;

        detailPanel.removeAll();

        JLabel title = new JLabel("Case #" + c.getCaseId() + " — " + c.getClientName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(30, 40, 55));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 218, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        detailPanel.add(title);
        detailPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        detailPanel.add(sep);
        detailPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        detailPanel.add(detailRow("Case Type", c.getCaseType()));
        detailPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        detailPanel.add(detailRow("Status", c.getStatus()));
        detailPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        detailPanel.add(detailRow("Hearing Date",
            c.getHearingDate() != null ? c.getHearingDate().toString() : "Not set"));
        detailPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        detailPanel.add(detailRow("Description",
            c.getDescription() != null ? c.getDescription() : "No description"));

        detailPanel.revalidate();
        detailPanel.repaint();
    }

    private JPanel detailRow(String label, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setBackground(new Color(255, 255, 255));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel lbl = new JLabel(label + ": ");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(100, 115, 135));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        val.setForeground(new Color(30, 40, 55));

        row.add(lbl);
        row.add(val);
        return row;
    }

    private JPanel legendItem(Color color, String label) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setBackground(new Color(240, 243, 248));

        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(16, 16));
        swatch.setBorder(new LineBorder(new Color(210, 218, 230), 1));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(80, 95, 115));

        item.add(swatch);
        item.add(lbl);
        return item;
    }
}