package view;

import controller.DonorController;
import javax.swing.*;
import java.awt.*;

//the first screen the admin login page is fixed for this coursework
public class LoginFrame extends JFrame{
    private JTextField tfUsername = new JTextField(15);
    private JPasswordField pfPassword = new JPasswordField(15);

    public LoginFrame(DonorController controller) {
        super("HemoLink - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        JButton btnLogin = new JButton("Login");
        form.add(new JLabel("Username"));
        form.add(tfUsername);
        form.add(new JLabel("Password"));
        form.add(pfPassword);
        form.add(new JLabel());
        form.add(btnLogin);
        add(form);
        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> {
            String password = new String(pfPassword.getPassword());
            if (tfUsername.getText().equals("admin") && password.equals("admin123")) {
                new Homepage(controller).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        });
    }
}
