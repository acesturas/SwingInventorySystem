package app.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.NumberFormatter;

import elements.AttributeButton;

public class MainView extends JFrame {

    private static final long serialVersionUID = 1L;

    public JPanel splitPaneContainer;
    public JSplitPane splitPane;

    public JLabel qtyLabel;
    public JLabel statusLabel;
    public JLabel scanLabel;
    public JPanel inputPanel;
    
    public String type;

    public JTextField scannerFieldTab1;
    public JTextField scannerFieldTab2;
    public JFormattedTextField scannerFieldQty;
    public JButton okBtn;
    public JCheckBox okCheckBox;
    public JLabel chckLabel;
    
    public JToggleButton inButton;
    public JToggleButton outButton;
    public JButton logoutButton;
    public JTable table;

    public JPanel bottomPanelContainer;
    public JPanel bottomPanel;
    public JToggleButton tab1;
    public JToggleButton tab2;
    public JLabel userAssigned;
    public JButton lock;
    

    public JPanel topPanelContainer;
    public JPanel topLeftPanel;
    public JPanel topRightPanel;
    public JSplitPane splitAttributePanel;
    
    public JPanel attributeControlPanel;
    public JPanel attributeContentPanel;
    public JScrollPane attributeButtonsContainer;
    

    public JButton addAttrBtn;
    public JButton removeAttrBtn;
    public JButton firstButton;
    public JButton prevButton;
    public JButton nextButton;
    public JButton lastButton;
    
    public Color mainFrameBg;
    public JPanel overlay;
    
    public AttributeButton generalButton = new AttributeButton(' ', " ");

    public MainView() {
        initUI();
        overlay = new JPanel();
        overlay.setOpaque(true);
        overlay.setBackground(new Color(0, 0, 0, 180)); // Black with transparency

        setGlassPane(overlay);
        overlay.setVisible(false);
    }
    



    private void initUI() {

        setTitle("Inventory System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());
        mainFrameBg = getContentPane().getBackground();

        

        /* ================= TOP PANEL ================= */
        topPanelContainer = new JPanel(new BorderLayout());
        topPanelContainer.setBackground(mainFrameBg);
        topPanelContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 0));
        
        topLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topLeftPanel.setPreferredSize(new Dimension(1400, 35));
        topLeftPanel.setBorder(
        	    BorderFactory.createMatteBorder(
        	        0, 0, 2, 0,   // top, left, bottom, right
        	        new Color(120, 120, 120)
        	    )
        	);
        topPanelContainer.setBorder(
        	    BorderFactory.createCompoundBorder(
        	            BorderFactory.createLineBorder(new Color(0, 0, 0), 0),
        	            BorderFactory.createEmptyBorder(20, 20, 0, 180)
        	        )
        	    );

        Font tabFont = new Font("Segoe UI", Font.BOLD, 15);

        tab1 = new JToggleButton("TAB 1");
        tab1.setFont(tabFont);
        tab1.setMargin(new Insets(0, 0, 0, 0));
        tab1.setBorderPainted(true);
        tab1.setContentAreaFilled(true);
        tab1.setPreferredSize(new Dimension(120, 40));
        tab1.setBackground(new Color(222, 224, 229));
        tab1.setForeground(Color.BLACK);


        tab2 = new JToggleButton("TAB 2");
        tab2.setFont(tabFont);
        tab2.setMargin(new Insets(0, 0, 0, 0));
        tab2.setBorderPainted(false);
        tab2.setContentAreaFilled(false);
        tab2.setPreferredSize(new Dimension(120, 40));
        tab2.setBackground(new Color(122, 123, 123));
        tab2.setForeground(new Color(162, 164, 168));
        

        tab1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
		userAssigned = new JLabel("User: null");
        userAssigned.setFont(new Font("Segoe UI", Font.BOLD, 24));
        userAssigned.setForeground(new Color(20, 157, 217));
        
        lock = new JButton("LOCK");
        lock.setFont(tabFont);
        lock.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        
        topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topRightPanel.setBorder(
        	    BorderFactory.createMatteBorder(
        	        0, 0, 2, 0,   // top, left, bottom, right
        	        new Color(20, 157, 217)
        	    )
        	);
        topRightPanel.setOpaque(false);
        topRightPanel.add(userAssigned);
        topRightPanel.add(lock);
        

        ButtonGroup tabGroup = new ButtonGroup();
        tabGroup.add(tab1);
        tabGroup.add(tab2);

        // Default selection
        tab1.setSelected(true);
        topLeftPanel.add(tab1);
        topLeftPanel.add(tab2);

		topPanelContainer.add(topLeftPanel, BorderLayout.WEST);
		topPanelContainer.add(topRightPanel, BorderLayout.EAST);

        add(topPanelContainer, BorderLayout.NORTH);
        
       

        /* ================= TABLE ================= */
        String[] columns = {
        		"DtId",
                "Barcode",
                "Type",
                "Created by",
                "Created on",
                "Qty",
                "Attributes"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.BOLD, 40));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 40));
        table.setRowHeight(70);
        table.setDefaultEditor(Object.class, null);
        table.removeColumn(table.getColumnModel().getColumn(0));

//        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        

     // Center alignment for headers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
        	 /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
        	    public Component getTableCellRendererComponent(
        	            JTable table, Object value, boolean isSelected,
        	            boolean hasFocus, int row, int column) {

        	        super.getTableCellRendererComponent(
        	                table, value, isSelected, hasFocus, row, column);

        	        setHorizontalAlignment(SwingConstants.CENTER);

        	        if (!isSelected) {
        	            if ("OUT".equalsIgnoreCase(String.valueOf(value))) {
        	                setForeground(Color.RED);
        	            } else {
        	                setForeground(Color.BLACK);
        	            }
        	        }

        	        return this;
        	    }
        };
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        

	     // Set preferred column widths
	     int[] widths = {250, 10, 180, 400, 20, 100};
	
	     for (int i = 0; i < widths.length; i++) {
	         table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
	     }
	     
//	     table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
//	     table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(this, new JCheckBox(), table));
	     
	     //headers not draggable
	     table.getTableHeader().setReorderingAllowed(false);

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        /* ================= ATTRIBUTE PANEL ================= */
        attributeButtonsContainer = new JScrollPane();
        attributeControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        attributeControlPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        
        Font controlFont = new Font("Segoe UI", Font.PLAIN, 25);
        
        addAttrBtn = new JButton("Add Attribute");
        addAttrBtn.setFont(controlFont);
        addAttrBtn.setPreferredSize(new Dimension(250, 45));

        removeAttrBtn = new JButton("Remove All Attribute");
        removeAttrBtn.setFont(controlFont);
        removeAttrBtn.setPreferredSize(new Dimension(300, 45));

        firstButton = new JButton();
        ImageIcon iconFirst = new ImageIcon(getClass().getResource("/icons/first_page_30dp_000000_FILL1_wght700_GRAD200_opsz24.png"));
        firstButton.setIcon(iconFirst);
        firstButton.setPreferredSize(new Dimension(50, 40));

        prevButton = new JButton();
        ImageIcon iconPrev = new ImageIcon(getClass().getResource("/icons/arrow_left_alt_30dp_000000_FILL1_wght700_GRAD200_opsz24.png"));
        prevButton.setIcon(iconPrev);
        prevButton.setPreferredSize(new Dimension(70, 40));

        nextButton = new JButton();
        ImageIcon iconNext = new ImageIcon(getClass().getResource("/icons/arrow_right_alt_30dp_000000_FILL1_wght700_GRAD200_opsz24.png"));
        nextButton.setIcon(iconNext);
        nextButton.setPreferredSize(new Dimension(70, 40));

        lastButton = new JButton();
        ImageIcon iconLast = new ImageIcon(getClass().getResource("/icons/last_page_30dp_000000_FILL1_wght700_GRAD200_opsz24.png"));
        lastButton.setIcon(iconLast);
        lastButton.setPreferredSize(new Dimension(50, 40));
        

        addAttrBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeAttrBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        firstButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        prevButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lastButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        

        attributeControlPanel.add(addAttrBtn);
        attributeControlPanel.add(removeAttrBtn);
        attributeControlPanel.add(firstButton);
        attributeControlPanel.add(prevButton);
        attributeControlPanel.add(nextButton);
        attributeControlPanel.add(lastButton);
        attributeControlPanel.setBackground(new Color(66, 130, 158));


        attributeContentPanel = new JPanel();
        attributeContentPanel.setLayout(new BoxLayout(attributeContentPanel, BoxLayout.Y_AXIS));
        attributeContentPanel.setBackground(new Color(191, 194, 199));

        attributeButtonsContainer = new JScrollPane(attributeContentPanel);
        attributeButtonsContainer.setBorder(BorderFactory.createEmptyBorder());

        attributeButtonsContainer.getVerticalScrollBar().setUnitIncrement(90);
        
        /* ================= SPLIT PANE ================= */
        splitAttributePanel = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                attributeControlPanel,
                attributeButtonsContainer
                );

        splitAttributePanel.setDividerSize(0);
        splitAttributePanel.setBorder(BorderFactory.createEmptyBorder());
        
        splitPaneContainer = new JPanel(new BorderLayout());
        
        splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollPane,
                splitAttributePanel);
        
        splitPane.setDividerSize(0);
        splitPane.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120), 1));
        
        splitPaneContainer.add(splitPane);
        splitPaneContainer.setBorder(BorderFactory.createEmptyBorder(1, 20, 0, 0));
        

        add(splitPaneContainer, BorderLayout.CENTER);



        /* ================= RIGHT PANEL ================= */
        JPanel rightPanelContainer = new JPanel(new GridLayout());
        rightPanelContainer.setPreferredSize(new Dimension(180, 0));
        
        JPanel rightPanel = new JPanel(new GridLayout(2, 1));
        
        rightPanelContainer.setBorder(BorderFactory.createEmptyBorder(1, 10, 0, 20));
        
        rightPanel.setPreferredSize(new Dimension(180, 0));

        Font btnFont = new Font("Segoe UI", Font.BOLD, 24);

        inButton = new JToggleButton("IN");
        outButton = new JToggleButton("OUT");		

        inButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        outButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        inButton.setFont(btnFont);
        outButton.setFont(btnFont);

        ButtonGroup group = new ButtonGroup();
        group.add(inButton);
        group.add(outButton);

        inButton.setSelected(true);

        rightPanel.add(inButton);
        rightPanel.add(outButton);
        rightPanelContainer.add(rightPanel);

        add(rightPanelContainer, BorderLayout.EAST);

        setVisible(true);
        
        /* ================= BOTTOM PANEL ================= */
        bottomPanelContainer = new JPanel(new BorderLayout());
        bottomPanelContainer.setBackground(new Color(214, 217, 223));
        bottomPanelContainer.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        
        bottomPanel = new JPanel(new BorderLayout());
//        bottomPanel.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120), 1));

        inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        inputPanel.setBackground(new Color(214, 217, 223));

        scanLabel = new JLabel("Scanner:");
        scanLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));

        scannerFieldTab1 = new JTextField(20);
        scannerFieldTab1.setFont(new Font("Segoe UI", Font.BOLD, 25));
        scannerFieldTab1.setPreferredSize(new Dimension(300, 50));

        scannerFieldTab2 = new JTextField(20);
        scannerFieldTab2.setFont(new Font("Segoe UI", Font.BOLD, 25));
        scannerFieldTab2.setPreferredSize(new Dimension(300, 50));
        scannerFieldTab2.setVisible(false);

        okBtn = new JButton("OK");
        okBtn.setFont(new Font("Segoe UI", Font.BOLD, 25));
        okBtn.setPreferredSize(new Dimension(100, 50));
        okBtn.setVisible(false);
        okBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        qtyLabel = new JLabel("Quantity:");
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        
        statusLabel = new JLabel("");
        statusLabel.setFont(new Font("Arial Narrow", Font.BOLD, 40));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));

        NumberFormat format = NumberFormat.getIntegerInstance();
        NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(Integer.class);
        formatter.setAllowsInvalid(false);
        formatter.setMinimum(1);
        
        scannerFieldQty = new JFormattedTextField(formatter);
        scannerFieldQty.setEnabled(false);
        scannerFieldQty.setValue(1);
        scannerFieldQty.setFont(new Font("Segoe UI", Font.BOLD, 25));
        scannerFieldQty.setPreferredSize(new Dimension(80, 50));
        
        okCheckBox = new JCheckBox();
        okCheckBox.setVisible(false);
        okCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        chckLabel = new JLabel("Auto");
        chckLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        chckLabel.setVisible(false);
        

    	Timer timer = new Timer(250, e -> {
    		
    	    if (scannerFieldQty.getBackground().equals(Color.WHITE)) {
    	    	scannerFieldQty.setBackground(Color.RED);
    	    	scannerFieldQty.setForeground(Color.WHITE);
    	    } else {
    	    	scannerFieldQty.setBackground(Color.WHITE);
    	    	scannerFieldQty.setForeground(Color.BLACK);
    	    }
    		if((int) scannerFieldQty.getValue() > 1) {
    	    	scannerFieldQty.setBackground(Color.WHITE);
    	    	scannerFieldQty.setForeground(Color.BLACK);
     	    }
    	});

    	timer.start();

        inputPanel.add(scanLabel);
        inputPanel.add(scannerFieldTab1);
        inputPanel.add(scannerFieldTab2);
        inputPanel.add(qtyLabel);
        inputPanel.add(scannerFieldQty);
        inputPanel.add(okBtn);
        inputPanel.add(okCheckBox);
        inputPanel.add(chckLabel);
        bottomPanel.add(statusLabel);

        bottomPanel.add(inputPanel, BorderLayout.WEST);
        bottomPanelContainer.setBackground(mainFrameBg);
        bottomPanelContainer.add(bottomPanel);

        add(bottomPanelContainer, BorderLayout.SOUTH);

        // Set the initial divider position after the frame is displayed
        SwingUtilities.invokeLater(() -> {
            splitPane.setDividerLocation(0.45);
        });
        
    }
    
    
    
}