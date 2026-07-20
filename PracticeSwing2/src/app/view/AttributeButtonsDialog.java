package app.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import elements.AttributeButtonWithoutSC;
import elements.SelectionListener;

public class AttributeButtonsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private String selectedValue;

    private final ButtonGroup group = new ButtonGroup();

    public AttributeButtonsDialog(
            JFrame parent,
            String attributeName,
            List<String> attributeValues,
            String currentValue,
            SelectionListener listener) {

        super(parent, "Select " + attributeName, true);

        setSize(1000, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ================= TITLE =================

        JLabel title = new JLabel("Select " + attributeName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        content.add(title, BorderLayout.NORTH);

        // ================= BUTTON PANEL =================

        JPanel buttonPanel = new JPanel(new GridLayout(0, 4, 15, 15));

        for (String value : attributeValues) {

        	AttributeButtonWithoutSC btn = new AttributeButtonWithoutSC(value);

            btn.setPreferredSize(new Dimension(220, 65));
            btn.setFocusable(true);
            group.add(btn);

            if (value.equals(currentValue)) {
                btn.setSelected(true);
                selectedValue = value;
            }
            
            buttonPanel.add(btn);

            btn.addActionListener(e -> {
                if (btn.isSelected()) {
                    selectedValue = value;
                    if (listener != null) {
                        listener.onSelected(value);
                    }

                    dispose();
                }
            });
        }

        JScrollPane scrollPane = new JScrollPane(buttonPanel);
        scrollPane.setBorder(null);

        content.add(scrollPane, BorderLayout.CENTER);

        add(content);
    }

    public String getSelectedValue() {
        return selectedValue;
    }
}