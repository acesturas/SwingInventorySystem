package app.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import app.model.AttributeValue;

public class AttributeSelectionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public JButton saveButton = new JButton("Save Selection");

    // map: attribute_id -> checkbox
    private Map<Integer, JCheckBox> checkMap = new HashMap<>();

    public AttributeSelectionDialog(JFrame parent,
                                    List<AttributeValue> attributes,
                                    List<AttributeValue> selectedAttributes) {

        super(parent, "Select Attributes", true);

        setSize(1000, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // ================= MAIN CONTAINER =================

        JPanel content = new JPanel(new BorderLayout(20, 20));
//        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ================= TITLE =================

        JLabel title = new JLabel("Select Attributes");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        content.add(title, BorderLayout.NORTH);

        // ================= CHECKBOX PANEL =================

        JPanel cbPanel = new JPanel(new GridLayout(0, 4, 15, 15));
//        cbPanel.setBackground(Color.WHITE);

        // build checkboxes from DB
        for (AttributeValue attr : attributes) {

            JCheckBox cb = new JCheckBox(attr.getName());

            cb.setFont(new Font("Segoe UI", Font.PLAIN, 30));
//            cb.setBackground(Color.WHITE);
            cb.setFocusPainted(false);

            checkMap.put(attr.getId(), cb);

            if (!selectedAttributes.isEmpty()) {

                int i = 0;

                for (AttributeValue a : selectedAttributes) {

                    System.out.println(i);

                    if (attr.getName().equals(a.getName())) {

                        System.out.println("aselectedAttributes: "
                                + attr.getName() + " = " + a.getName());

                        cb.setSelected(true);
                    }

                    System.out.println("selectedAttributes: "
                            + attr.getName() + " - " + a.getName());

                    i++;
                }
            }

            addLeft(cbPanel, cb);
        }

        JScrollPane scroll = new JScrollPane(cbPanel);
        scroll.setBorder(null);
//        scroll.getViewport().setBackground(Color.WHITE);

        content.add(scroll, BorderLayout.CENTER);

        // ================= BOTTOM =================

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
//        bottom.setBackground(Color.WHITE);

        saveButton.setPreferredSize(new Dimension(180, 45));
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 15));

        bottom.add(saveButton);

        content.add(bottom, BorderLayout.SOUTH);

        add(content);
    }

    // ================= CHECKBOX CARD =================

    private void addLeft(JPanel panel, JCheckBox checkBox) {

        JPanel row = new JPanel(new BorderLayout());

//        row.setBackground(Color.WHITE);

//        row.setBorder(
//                BorderFactory.createCompoundBorder(
//                        BorderFactory.createLineBorder(
//                                new Color(210, 210, 210)),
//                        BorderFactory.createEmptyBorder(
//                                12, 12, 12, 12)));

        row.setPreferredSize(new Dimension(200, 60));

        row.add(checkBox, BorderLayout.WEST);

        panel.add(row);
    }

    // ================= ACCESS SELECTED =================

    public Map<Integer, JCheckBox> getCheckMap() {
        return checkMap;
    }
}