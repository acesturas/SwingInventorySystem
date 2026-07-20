package elements;

import java.awt.Component;

import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JTable;

public class ButtonEditor extends DefaultCellEditor {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JButton button;
    private JTable table;
    private AttributeButtonListener listener;

    public ButtonEditor(JFrame parent, JCheckBox checkBox, JTable table, AttributeButtonListener listener) {
        super(checkBox);

        this.setTable(table);
        this.setListener(listener);
        button = new JButton();

        button.addActionListener(e -> {

        	int row = table.convertRowIndexToModel(table.getEditingRow());

        	String dtId = table.getModel().getValueAt(row, 0).toString();
        	String barcode = table.getModel().getValueAt(row, 1).toString();

        	listener.onAttributeButtonClicked(dtId, barcode);

        	fireEditingStopped();
        });
    }

    @Override
    public Component getTableCellEditorComponent(
            JTable table,
            Object value,
            boolean isSelected,
            int row,
            int column) {

        button.setText(value.toString());
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return button.getText();
    }



	public JTable getTable() {
		return table;
	}

	public void setTable(JTable table) {
		this.table = table;
	}

	public AttributeButtonListener getListener() {
		return listener;
	}

	public void setListener(AttributeButtonListener listener) {
		this.listener = listener;
	}
}