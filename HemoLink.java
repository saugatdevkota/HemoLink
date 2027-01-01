import controller.DonorController;
import model.DonorModel;
import view.LoginFrame;
import javax.swing.*;
import java.io.IOException;

//HemoLink is the main class that starts the application. It creates the model, controller, and view, and displays the login frame.
//Model- the data kept in ArrayList, Queue and saved in a text file.
//View- the GUI that the user interacts with.
//Controller- the logic that connects the model and view, and handles user input.

public class HemoLink {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DonorModel model = new DonorModel("donors.txt");
                DonorController controller = new DonorController(model);
                new LoginFrame(controller).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load donors: " + e.getMessage());
            }
        });
    }
}
