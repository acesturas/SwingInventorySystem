package app;

import app.controller.InventoryController;
import app.view.MainView;

public class Main {

	public static void main(String[] args) {
		
		//para magkaroon ng kulay yung buttons and gumanda yung UI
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
        new InventoryController(main);

        main.setVisible(true);
	}

}
	