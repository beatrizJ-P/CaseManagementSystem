import model.CaseController;
import ui.CreateCaseUI;
import ui.CaseSearchUI;
import ui.CaseUI;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CaseController controller = new CaseController();

            JFrame launcher = new JFrame("Case Management System");
            launcher.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            launcher.setExtendedState(JFrame.MAXIMIZED_BOTH);

            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBackground(new Color(240, 243, 248));

            JPanel centerPanel = new JPanel();
            centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
            centerPanel.setBackground(new Color(240, 243, 248));

            JLabel title = new JLabel("Case Management System");
            title.setFont(new Font("Segoe UI", Font.BOLD, 36));
            title.setForeground(new Color(30, 40, 55));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel subtitle = new JLabel("Legal Consultant Portal");
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            subtitle.setForeground(new Color(100, 115, 135));
            subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            subtitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 50, 0));

            JButton createBtn = makeButton("Create Case");
            JButton searchBtn = makeButton("Search Cases");
            JButton viewBtn   = makeButton("View All Cases");

            createBtn.addActionListener(e -> new CreateCaseUI(controller).setVisible(true));
            searchBtn.addActionListener(e -> new CaseSearchUI(controller).setVisible(true));
            viewBtn.addActionListener(e -> new CaseUI(controller).setVisible(true));

            centerPanel.add(title);
            centerPanel.add(subtitle);
            centerPanel.add(createBtn);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            centerPanel.add(searchBtn);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            centerPanel.add(viewBtn);

            mainPanel.add(centerPanel);
            launcher.setContentPane(mainPanel);
            launcher.setVisible(true);
        });
    }

    static JButton makeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(59, 130, 246));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }
}