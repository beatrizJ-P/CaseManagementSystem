import controller.CaseController;
import ui.CreateCaseUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CaseController controller = new CaseController();
            CreateCaseUI createCaseUI = new CreateCaseUI(controller);
            createCaseUI.setVisible(true);
        });
    }
}