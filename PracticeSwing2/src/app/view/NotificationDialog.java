package app.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

public class NotificationDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JLabel titleLabel;
    private JLabel messageLabel;
    private JPasswordField passwordField;

    private JButton okBtn;

    private boolean confirmed = false;
    
    private String password;

    public NotificationDialog(MainView parent,
                              String title,
                              String message,
                              boolean isPassword) {

        super(parent, title, true);
    	setUndecorated(true);

        initialize(parent, title, message, isPassword);
    }

    @SuppressWarnings("deprecation")
	private void initialize(MainView parent, String title,
                            String message,
                            boolean isPassword) {

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        setSize(500, isPassword ? 260 : 200);
        setLocationRelativeTo(getParent());
        setResizable(false);

        // ===== Center Panel =====

        JPanel centerPanel = new JPanel();
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        centerPanel.setLayout(new GridLayout(isPassword ? 3 : 2, 1, 0, 10));

        titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        messageLabel = new JLabel(
                "<html><center>" + message + "</center></html>",
                SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        centerPanel.add(titleLabel);
        centerPanel.add(messageLabel);

        if (isPassword) {

            passwordField = new JPasswordField();
            passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            passwordField.setPreferredSize(new Dimension(300, 40));

            centerPanel.add(passwordField);

            getRootPane().setDefaultButton(okBtn);
        }

        // ===== Buttons =====

        okBtn = new JButton("OK");
        okBtn.setPreferredSize(new Dimension(120, 40));


        okBtn.addActionListener(e -> {
        	if(!isPassword) {
    			dispose();
        	} else {
            	if(!confirmed) {
                    confirmed = true;
                    password = passwordField.getText();
                    passwordField.setText("");
                    messageLabel.setText("Type the password again to unlock");
                    passwordField.requestFocus();
            	} else {
            		if(passwordField.getText().equals(password)) {
            			parent.overlay.setVisible(false);
            			dispose();
            		}
            	}
        	}
        });


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(okBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        if (isPassword) {
            getRootPane().setDefaultButton(okBtn);
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getPassword() {
        return passwordField == null
                ? ""
                : new String(passwordField.getPassword());
    }
}