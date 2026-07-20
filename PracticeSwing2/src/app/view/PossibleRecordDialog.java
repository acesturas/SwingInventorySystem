package app.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import app.model.ItemAttribute;
import app.model.PossibleRecord;

public class PossibleRecordDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JLabel titleLabel;
	private JLabel barcodeHeader;
	private List<JLabel> attributes;
	
	private PossibleRecord selectedRecord;
	
	public PossibleRecord getSelectedRecord() {
		return selectedRecord;
	}

	public void setSelectedRecord(PossibleRecord selectedRecord) {
		this.selectedRecord = selectedRecord;
	}
	
	

	public JLabel getTitleLabel() {
		return titleLabel;
	}

	public void setTitleLabel(JLabel titleLabel) {
		this.titleLabel = titleLabel;
	}

	public JLabel getBarcodeHeader() {
		return barcodeHeader;
	}

	public void setBarcodeHeader(JLabel barcodeHeader) {
		this.barcodeHeader = barcodeHeader;
	}

	public List<JLabel> getAttributes() {
		return attributes;
	}

	public void setAttributes(List<JLabel> attributes) {
		this.attributes = attributes;
	}

	public PossibleRecordDialog(MainView view,
			String title,
			List<PossibleRecord> records) {
		
		super(view, title);
		
		initialize(view, title, records);
	}

	private void initialize(MainView view, String title, List<PossibleRecord> records) {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        setSize(1500, 800);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        generateBox(records);
	}
	
	
	private void generateBox(List<PossibleRecord> records) {

		JPanel mainPanel = new JPanel(new GridBagLayout());
		mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		mainPanel.setBackground(Color.WHITE);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.NORTHWEST;
		gbc.weightx = 1.0;
		gbc.weighty = 0;

		int col = 0;
		int row = 0;

		for (PossibleRecord record : records) {

		    StringBuilder html = new StringBuilder("<html>");

		    html.append("<div style='padding:10px;'>");
		    html.append("<span style='font-size:35px'><b>")
		        .append(record.getBarcode())
		        .append("</b></span><hr><br>");

		    if(record.getAttributes() != null) {

			    for (ItemAttribute attr : record.getAttributes()) {
			        html.append("<b>")
			            .append(attr.getName())
			            .append("</b>: ")
			            .append(attr.getValue())
			            .append("<br>");
			    }

			    html.append("</div></html>");
		    }
		    

		    JButton button = new JButton(html.toString());
		    Color originalBackground = button.getBackground();
		    
		    button.setHorizontalAlignment(SwingConstants.LEFT);
		    button.setVerticalAlignment(SwingConstants.TOP);
		    button.setFont(new Font("Segoe UI", Font.PLAIN, 30));
//		    button.setPreferredSize(new Dimension(250, Integer.MAX_VALUE));
		    button.setFocusPainted(false);
		    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		    
		    
		    button.addMouseListener(new MouseAdapter() {

		        @Override
		        public void mouseEntered(MouseEvent e) {
		            button.setBackground(Color.yellow);
		        }

		        @Override
		        public void mouseExited(MouseEvent e) {
		            button.setBackground(originalBackground);
		        }

		        @Override
		        public void mousePressed(MouseEvent e) {
		            button.setBackground(new Color(107, 211, 255));
		            button.setForeground(Color.black);
		        }

		        @Override
		        public void mouseReleased(MouseEvent e) {
		            button.setBackground(new Color(66, 130, 158));
		        }
		    });

		    button.addActionListener(e -> {
		        System.out.println("Selected: " + record.getBarcode());
		        selectedRecord = record;
		        dispose();
		    });

		    gbc.gridx = col;
		    gbc.gridy = row;

		    mainPanel.add(button, gbc);

		    col++;

		    if (col == 4) {
		        col = 0;
		        row++;
		    }
		}

		JScrollPane scroll = new JScrollPane(mainPanel);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(Color.WHITE);
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		add(scroll, BorderLayout.CENTER);
	}
	
	
}
