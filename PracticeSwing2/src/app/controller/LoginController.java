package app.controller;

import javax.swing.JOptionPane;

import app.model.UserDAO;
import app.view.LoginView;
import app.view.MainView;

public class LoginController {

    private LoginView loginView;

    public LoginController(LoginView view) {
        this.loginView = view;

        view.loginButton.addActionListener(e -> login());
    }

    private void login() {
        String user = loginView.userField.getText();
        String pass = new String(loginView.passField.getPassword());

        boolean ok = false;
		try {
			ok = UserDAO.login(user, pass);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        if (ok) {
            loginView.dispose();
            try {
                for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        javax.swing.UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            MainView main = new MainView();
            new app.controller.InventoryController(main);

            main.setVisible(true);
            System.out.println("Login Successful!");
        } else {
            JOptionPane.showMessageDialog(loginView, "Invalid login");
        }
    }

}
