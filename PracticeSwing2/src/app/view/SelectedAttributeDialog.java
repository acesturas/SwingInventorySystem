package app.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

import app.model.LiveLogAttribute;

public class SelectedAttributeDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public JTable table;
    private DefaultTableModel model;
    private JButton closeBtn;

    public SelectedAttributeDialog(MainView parent, String dtId, String barcode, LinkedList<LiveLogAttribute> attributeLog) {
        super(parent, "Attributes - " + barcode, true);
    	System.out.println("dtId: " + dtId + " barcode: " + barcode);
        
        initialize(parent, dtId, barcode, attributeLog);
    }

private void initialize(MainView parent, String dtId, String barcode, LinkedList<LiveLogAttribute> attributeLog) {
	setUndecorated(true);
	setLayout(new BorderLayout());

	getRootPane().setBorder(
	        BorderFactory.createLineBorder(new Color(170, 170, 170), 2));

    // ===================== TABLE =====================

    model = new DefaultTableModel(
            new String[]{"DtId", "Attribute", "Value"}, 0) {

        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    
    table = new JTable(model) {

        private static final long serialVersionUID = 1L;

        @Override
        public Component prepareRenderer(
                TableCellRenderer renderer,
                int row,
                int column) {

            Component c =
                    super.prepareRenderer(renderer, row, column);

            if (!isRowSelected(row)) {

                if (row % 2 == 0) {
                    c.setForeground(Color.BLACK);
                    c.setBackground(Color.WHITE);
                } else {
                    c.setForeground(Color.WHITE);
                    c.setBackground(new Color(66, 130, 158));
                }
            }

            return c;
        }
    };

    table.setRowHeight(40);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    table.setGridColor(new Color(225,225,225));
    table.setShowVerticalLines(false);
    table.setShowHorizontalLines(true);

    table.setIntercellSpacing(new Dimension(0,1));

    table.setSelectionBackground(new Color(210,230,255));
    table.setSelectionForeground(Color.BLACK);

    table.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 15));

    table.getTableHeader().setBackground(
            new Color(235,235,235));

    table.getTableHeader().setForeground(Color.BLACK);

    table.getTableHeader().setPreferredSize(
            new Dimension(0,40));

    table.getTableHeader().setReorderingAllowed(false);
    table.getTableHeader().setResizingAllowed(false);

    JScrollPane scrollPane = new JScrollPane(table);

    scrollPane.setBorder(
            BorderFactory.createLineBorder(
                    new Color(200,200,200)));

    scrollPane.getViewport().setBackground(Color.WHITE);

    // ===================== CLOSE BUTTON =====================

    closeBtn = new JButton("Close");

    closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
    closeBtn.setPreferredSize(new Dimension(140,42));

    closeBtn.setFocusPainted(false);

    closeBtn.addActionListener(e -> {
        dispose();

        if (parent.tab1.isSelected()) {
            parent.scannerFieldTab1.requestFocus();
        } else {
            parent.scannerFieldTab2.requestFocus();
        }
    });

    JPanel bottomPanel = new JPanel();
    bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    bottomPanel.setBackground(Color.WHITE);
    bottomPanel.add(closeBtn);

    // ===================== MAIN =====================

    JPanel content = new JPanel(new BorderLayout(15,15));
    content.setBackground(Color.WHITE);

    content.setBorder(
            BorderFactory.createEmptyBorder(
                    15,15,15,15));

    content.add(scrollPane, BorderLayout.CENTER);
    content.add(bottomPanel, BorderLayout.SOUTH);

    add(content);

    setPreferredSize(new Dimension(550, 420));
    pack();
    setLocationRelativeTo(getParent());

    loadAttributes(dtId, barcode, attributeLog);
    
    TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    table.setRowSorter(sorter);

    sorter.setSortKeys(List.of(
            new RowSorter.SortKey(0, SortOrder.ASCENDING)
    ));

    sorter.sort();
}

    private void loadAttributes(String dtId, String barcode, LinkedList<LiveLogAttribute> attributeLog) {
//    	model.setRowCount(0);
    	int i = 0;
    	
		for (LiveLogAttribute row : attributeLog) {
			System.out.print(i + ": ");
			System.out.print(dtId.equals(String.valueOf(row.getDtId())) && barcode.equals(row.getBarcode().toString()));
			System.out.println(" " + row.getDtId() + " " + row.getBarcode() + " " + row.getAttrname() + " " + row.getAttrValue());
			
			if(dtId.equals(String.valueOf(row.getDtId())) && barcode.equals(row.getBarcode().toString())) {
		
					  model.addRow(new Object[] {
							row.getDtId(),
							row.getAttrname(), // Attribute Name
							row.getAttrValue()  // Attribute Value
		              });
			  }
			
			  i++;

		}

    }

    public DefaultTableModel getModel() {
        return model;
    }
}