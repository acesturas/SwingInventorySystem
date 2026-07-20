package app.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginView extends JFrame {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public JButton loginButton;
    public JTextField userField;
    public JPasswordField passField;

    public LoginView() {
        initUI();
    }

    private void initUI() {

        setTitle("Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 🌐 Fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Main background panel
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(30, 30, 30)); // dark theme

        // Card panel (login box)
        JPanel card = new JPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(350, 250));
        card.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy++;

        card.add(new JLabel("Username:"), gbc);

        userField = new JTextField(15);
        gbc.gridx = 1;
        card.add(userField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy++;

        card.add(new JLabel("Password:"), gbc);

        passField = new JPasswordField(15);
        gbc.gridx = 1;
        card.add(passField, gbc);

        // Button
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;

        card.add(loginButton, gbc);

        // Add card to background
        background.add(card);

        setContentPane(background);
    }
}