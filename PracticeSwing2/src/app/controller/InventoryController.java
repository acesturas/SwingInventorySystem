package app.controller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollBar;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

import app.db.DBConnection;
import app.model.AttributeValue;
import app.model.Inventory;
import app.model.InventoryDAO;
import app.model.ItemAttribute;
import app.model.LiveLog;
import app.model.LiveLogAttribute;
import app.model.PossibleRecord;
import app.model.Shortcut;
import app.view.AttributeButtonsDialog;
import app.view.AttributeSelectionDialog;
import app.view.MainView;
import app.view.NotificationDialog;
import app.view.PossibleRecordDialog;
import app.view.SelectedAttributeDialog;
import elements.AttributeButton;
import elements.ButtonEditor;
import elements.ButtonRenderer;
import elements.WrapLayout;

public class InventoryController {

    public MainView view;
    private InventoryDAO dao;    
    private final LinkedList<LiveLog> liveLog = new LinkedList<>();
    private final LinkedList<LiveLogAttribute> attributeLog = new LinkedList<>();
    private List<AttributeValue> selectedAttributes = new ArrayList<>();
    private List<ItemAttribute> selectedAttributeValues = new ArrayList<ItemAttribute>();
    private List<Shortcut> shortcutPool = new ArrayList<>();
    public SelectedAttributeDialog dialog;

    public InventoryController(MainView view) {
    	
        this.view = view;
        this.dao = new InventoryDAO();
        
        view.table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        System.out.println("!attributeLog.isEmpty(): " + !attributeLog.isEmpty());
        if(!attributeLog.isEmpty()) {
            System.out.println("attributeLog.get(0).toString(): " + attributeLog.get(0).toString());
        }

        view.table.getColumnModel().getColumn(5).setCellEditor(
        	    new ButtonEditor(
        	        view,
        	        new JCheckBox(),
        	        view.table,
        	        (dtId, barcode) -> {

        	            SelectedAttributeDialog dialog =
        	                    new SelectedAttributeDialog(
        	                            view,
        	                            dtId,
        	                            barcode,
        	                            attributeLog);

        	            dialog.setVisible(true);
        	        }));
        
    	try(Connection conn = DBConnection.createConnection()) {
    		view.userAssigned.setText("User: " + dao.getUser(conn));
		} catch (SQLException e) {
			e.printStackTrace();
		}

        initActions();

        for (char c : "qwertyuiop[]asdfghjkl;'\\zxcvbnm,./1234567890-=".toCharArray()) {
            shortcutPool.add(new Shortcut(c, false));
        }
        for (char c : "QWERTYUIOP[]ASDFGHJKL;'\\ZXCVBNM,./1234567890-=".toCharArray()) {
            shortcutPool.add(new Shortcut(c, true));
        }

        
		bindKey(
				view.scannerFieldTab1,
				JComponent.WHEN_FOCUSED,
			    KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
			    "goToAttributesPanel",
			    () -> {
			        view.scannerFieldTab1.setText("");
			        view.generalButton.requestFocusInWindow();
			    }
			);

		bindKey(
				view.topPanelContainer,
				JComponent.WHEN_IN_FOCUSED_WINDOW,
			    KeyStroke.getKeyStroke(KeyEvent.VK_KP_LEFT, 0),
			    "previous",
			    () -> {
		    		view.prevButton.doClick();
			    }
			);

		bindKey(
				view.topPanelContainer,
				JComponent.WHEN_IN_FOCUSED_WINDOW,
			    KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
			    "next",
			    () -> {
		    		view.nextButton.doClick();
			    }
			);

		bindKey(
				view.topPanelContainer,
				JComponent.WHEN_IN_FOCUSED_WINDOW,
			    KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0),
			    "InShortcut",
			    () -> {
		    		view.inButton.doClick();
			    }
			);

		bindKey(
				view.topPanelContainer,
				JComponent.WHEN_IN_FOCUSED_WINDOW,
			    KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0),
			    "OutShortcut",
			    () -> {
		    		view.outButton.doClick();
			    }
			);

		bindKey(
				view.topPanelContainer,
				JComponent.WHEN_IN_FOCUSED_WINDOW,
			    KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
			    "scanBarcode",
			    () -> {
			    	if(view.tab1.isSelected()) {
			    		view.scannerFieldTab1.requestFocus();
			    	} else {
			    		view.scannerFieldTab2.requestFocus();
			    	}
			    }
			);
        
    }

    private void bindKey(
            JComponent component,
            int conditon,
            KeyStroke keyStroke,
            String actionName,
            Runnable action) {

        InputMap im = component.getInputMap(conditon);
        ActionMap am = component.getActionMap();

        im.put(keyStroke, actionName);

        am.put(actionName, new AbstractAction() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
    

    private void addToLiveTable(String dtId, String barcode, String type, String created_by, int qty, List<ItemAttribute> selectedAttributeValues) {
    	
    	String created_on = LocalDateTime.now()
    	        .format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm:ss a"));    	
    	     
    	boolean canInsert = false;
    	
		for(ItemAttribute attr : selectedAttributeValues) {
			System.out.println("looping in 1st attr");
			canInsert = false;
	    	LiveLogAttribute toAdd = new LiveLogAttribute(Long.parseLong(dtId), barcode, String.valueOf(attr.getId()), attr.getName(), attr.getValue());
	    	
	    	if(attributeLog.size() == 0) {
    			System.out.println("1st record added");
    			canInsert = true;
	    		break;
	    	} else {
    			System.out.println("adding next record");
		    	for(LiveLogAttribute lg : attributeLog) {
	    			System.out.println("looping in 1st lg");
		    		if(lg.getDtId() == toAdd.getDtId() && lg.getAttrValue().equals(toAdd.getAttrValue())) {
		    			System.out.println("can insert was set to false");
		    			System.out.println(lg.getDtId() + " : " + lg.getAttrValue() + " : " + toAdd.getDtId() + " : " + toAdd.getAttrValue());
		    			canInsert = false;
			        	break;
		    		} else {
		    			System.out.println("can insert was set to true");
		    			canInsert = true;
		    		}
		    	}
		    	break;
	    	}
	    	
	    	
    	}
		
		if(canInsert) {
			System.out.println("can insert");
			for(ItemAttribute attr : selectedAttributeValues) {
				System.out.println("looping in 2nd attr");
		    	LiveLogAttribute toAdd = new LiveLogAttribute(Long.parseLong(dtId), barcode, String.valueOf(attr.getId()), attr.getName(), attr.getValue());

	    		attributeLog.addFirst(toAdd);
	    	}
		}

		
    	liveLog.addFirst(
    		    new LiveLog(
    		    		Long.parseLong(dtId),
	    		        barcode,
	    		        type,
	    		        created_by,
	    		        created_on,
	    		        qty,
	    		        attributeLog
    		    )
    		);



        // keep only latest 20
        if (liveLog.size() > 20) {
            liveLog.removeLast();
        }

        refreshLiveTable();
    }
    
    
    private void refreshLiveTable() {

        DefaultTableModel model = (DefaultTableModel) view.table.getModel();
        model.setRowCount(0);


        for (LiveLog row : liveLog) {

            model.addRow(new Object[] {
                row.getDtId(),
                row.getBarcode(),
                row.getType(),
                row.getCreatedBy(),
                row.getCreatedOn(),
                row.getQty(),
                "Show Attributes"
            });

        }
        
        
        
    }
    

    private void handleScan() throws Exception {
    	
        if (view.scannerFieldTab1.getText().trim().isEmpty()) return;
        
        try(Connection conn = DBConnection.createConnection()){
        	
            conn.setAutoCommit(false);
        	Inventory record = new Inventory();
        	
        	record.setDtId(0);
        	record.setBarcode(view.scannerFieldTab1.getText().trim());
        	record.setQty((Integer) view.scannerFieldQty.getValue());
        	record.setAttributes(selectedAttributeValues);
        	
        	System.out.println("record.getQty(): " + record.getQty());
        	
            int qty = record.getQty();
            String user = dao.getUser(conn);


            if (view.inButton.isSelected()) {
            	view.type = "IN";
            	System.out.println("BEFORE INSERTIN() selectedAttributeValues size is " + selectedAttributeValues.size());
            	try {

            		selectedAttributeValues.sort(Comparator.comparing(ItemAttribute::getId));
            		boolean success = dao.insertIN(record, user, selectedAttributeValues, conn);

                    if (success) {
    		    		conn.commit();
                    	view.bottomPanel.setBackground(new Color(0, 100, 0));
                    	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab1.getText());

                        addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues); // IN = +qty
                    }
                    
            	} catch (Exception e) {
        			e.printStackTrace();
            	    conn.rollback();
            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
            	    view.statusLabel.setText("Error: " + e.getMessage());
				}
            } else {
            	view.type = "OUT";
            	
            	try {
            		List<PossibleRecord> possibleRecords = null;
            		selectedAttributeValues.sort(Comparator.comparing(ItemAttribute::getId));
            		//nadoble yung pinasa na selectedAttributeValues kaya naging 11,11,12,12
            		int exactMatchDtId = dao.findDtIdOfExactMatch(record, user, selectedAttributeValues, conn);
            		System.out.println("exactMatchDtId: " + exactMatchDtId);
            		if(exactMatchDtId != 0) {
            			System.out.println("exactMatchDtId != 0");
            			possibleRecords = new ArrayList<PossibleRecord>();
            			PossibleRecord possibleRecord = dao.getExactRecordByDtId(exactMatchDtId, qty, conn);
            			possibleRecords.add(possibleRecord);
            			
            			PossibleRecord selected = possibleRecords.get(0);
            			
            			selectedAttributeValues.clear();
            		    System.out.println("selectedAttributeValues cleared!");
            		    if(selected.getAttributes() != null) {
//                		    for(ItemAttribute attr : selected.getAttributes()) {
//                    		    selectedAttributeValues.add(attr);
//                		    }
                		    selectedAttributeValues.addAll(selected.getAttributes());
            		    }

                    	System.out.println("BEFORE INSERTOUT() selectedAttributeValues size iss " + selectedAttributeValues.size());
            		    if (selected != null) {
            		    	try {  
            		    		System.out.println("selected.toString(): " + selected.toString());
	            		    	boolean outResult = dao.InsertOut(exactMatchDtId, selected, record.getQty(), user, conn);
	            		    	
	            		    	if(outResult) {
	            		    		conn.commit();
	            	            	view.bottomPanel.setBackground(new Color(0, 100, 0));
	            	            	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab1.getText());
	
	            	                addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues);
	            		    		System.out.println("selected.toString(): " + selected.toString());
//	                                addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues); // IN = +qty
	            	            }
            		    	} catch (Exception e) {
            					e.printStackTrace();
                        	    conn.rollback();
                        	    view.bottomPanel.setBackground(new Color(219, 40, 28));
                        	    view.statusLabel.setText("Error: " + e.getMessage());
                			}
            		    }
            		} else {
            			System.out.println("exactMatchDtId == 0");
            			try {
                			possibleRecords = dao.showPossibleRecords(view,  record, user, selectedAttributeValues, conn);
            			} catch (Exception e) {
            				e.printStackTrace();
                    	    conn.rollback();
                    	    view.bottomPanel.setBackground(new Color(219, 40, 28));
                    	    view.statusLabel.setText("Error: " + e.getMessage());
						}
            			if (possibleRecords != null) {
                			System.out.println("possibleRecords not empty");
                		    PossibleRecordDialog dialog =
                		            new PossibleRecordDialog(view,
                		                    "Possible Existing Records",
                		                    possibleRecords);

                		    dialog.setModal(true);
                		    dialog.setVisible(true);
                		    
                		    PossibleRecord selected = dialog.getSelectedRecord();

                        	System.out.println("BEFORE INSERTOUT() selectedAttributeValues size is " + selectedAttributeValues.size());
                		    if (selected != null) {
                    		    selectedAttributeValues.clear();
                    		    selectedAttributes.clear();
                    		    System.out.println("selectedAttributeValues cleared in BEFORE INSERTOUT()!");
                    		    if(selected.getAttributes() != null) {
//                        		    for(ItemAttribute attr : selected.getAttributes()) {
//                            		    selectedAttributeValues.add(attr);
//                        		    }
                    		        selectedAttributeValues.addAll(selected.getAttributes());
                    		    }

                    		    dialog.dispose();
                    		    
                    		    view.attributeContentPanel.removeAll();
                    		    
                    		    System.out.println("Selected Attributes:");

                    		    for (ItemAttribute a : selectedAttributeValues) {
                    		        AttributeValue av = new AttributeValue();
                    		        av.setId(a.getId());
                    		        av.setName(a.getName());
                    		        
                    		        selectedAttributes.add(av);
                    		    }
                    		    
                    		    for(AttributeValue aaa : selectedAttributes) {
                    		    	System.out.println(aaa.getId() + " = " + aaa.getName());
                    		    }
                    		    
                    		    //need to pass the selected attributes
                    		    loadAttributePanel(selectedAttributes, selectedAttributes);

								view.attributeContentPanel.revalidate();
								view.attributeContentPanel.repaint();
                    		    System.out.println("done loading loadAttributePanel");
                    		    
//                		    	try {
//    	            		    	boolean outResult = dao.InsertOut(selected.getDt_id(), selected, record.getQty(), user, conn);
//    	            		    	
//    	            		    	if(outResult) {
//    	            		    		conn.commit();
//    	                    		    selectedAttributeValues.clear();
//    	                    		    System.out.println("selectedAttributeValues cleared after clicking a possible record");
//    	            	            	view.bottomPanel.setBackground(new Color(0, 100, 0));
//    	            	            	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab1.getText());
//    	
//    	            	                addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues);
//    	            	            }
//                		    	} catch (Exception e) {
//                					e.printStackTrace();
//                            	    conn.rollback();
//                            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
//                            	    view.statusLabel.setText("Error: " + e.getMessage());
//                    			}
                		    } else {
                    		    selectedAttributeValues.clear();
                		    }
                		}
            		}
            	} catch (Exception e) {
        			e.printStackTrace();
            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
            	    view.statusLabel.setText("Error: " + e.getMessage());
				}
            }
        }
        
        


        view.scannerFieldTab1.setText("");
        view.scannerFieldTab1.requestFocus();
        view.scannerFieldTab1.setText("");
        
    	Timer timer = new Timer(3000, e -> {
	    	view.bottomPanel.setBackground(null);
	    	view.statusLabel.setText(null);
    	});

		timer.setRepeats(false);
    	timer.start();
    }
    

    private void handleScanWithQty() throws Exception {
    	
        if (view.scannerFieldTab2.getText().trim().isEmpty()) return;
        
        try(Connection conn = DBConnection.createConnection()){
        	
            conn.setAutoCommit(false);
        	Inventory record = new Inventory();
        	
        	record.setDtId(0);
        	record.setBarcode(view.scannerFieldTab2.getText().trim());
        	record.setQty((Integer) view.scannerFieldQty.getValue());
        	record.setAttributes(selectedAttributeValues);
        	
        	System.out.println("record.getQty(): " + record.getQty());
        	
            int qty = record.getQty();
            String user = dao.getUser(conn);


            if (view.inButton.isSelected()) {
            	view.type = "IN";
            	System.out.println("BEFORE INSERTIN() selectedAttributeValues size is " + selectedAttributeValues.size());
            	try {

            		selectedAttributeValues.sort(Comparator.comparing(ItemAttribute::getId));
            		boolean success = dao.insertIN(record, user, selectedAttributeValues, conn);

                    if (success) {
    		    		conn.commit();
                    	view.bottomPanel.setBackground(new Color(0, 100, 0));
                    	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab2.getText());

                        addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues); // IN = +qty
                    }
            	} catch (Exception e) {
            	    conn.rollback();
            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
            	    view.statusLabel.setText("Error: " + e.getMessage());
            	    e.printStackTrace();
				}
            } else {
            	view.type = "OUT";
            	
            	try {
            		List<PossibleRecord> possibleRecords = null;
            		selectedAttributeValues.sort(Comparator.comparing(ItemAttribute::getId));
            		int exactMatchDtId = dao.findDtIdOfExactMatch(record, user, selectedAttributeValues, conn);
            		System.out.println("exactMatchDtId: " + exactMatchDtId);
            		if(exactMatchDtId != 0) {
            			System.out.println("exactMatchDtId != 0");
            			possibleRecords = new ArrayList<PossibleRecord>();
            			PossibleRecord possibleRecord = dao.getExactRecordByDtId(exactMatchDtId,qty,  conn);
            			possibleRecords.add(possibleRecord);
            			
            			PossibleRecord selected = possibleRecords.get(0);
            			
            			selectedAttributeValues.clear();
            		    System.out.println("selectedAttributeValues cleared!");
            		    for(ItemAttribute attr : selected.getAttributes()) {
                		    selectedAttributeValues.add(attr);
            		    }

                    	System.out.println("BEFORE INSERTOUT() selectedAttributeValues size iss " + selectedAttributeValues.size());
            		    if (selected != null) {
            		    	try {  
            		    		System.out.println("selected.toString(): " + selected.toString());
	            		    	boolean outResult = dao.InsertOut(exactMatchDtId, selected, record.getQty(), user, conn);
	            		    	
	            		    	if(outResult) {
	            		    		conn.commit();
	            	            	view.bottomPanel.setBackground(new Color(0, 100, 0));
	            	            	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab2.getText());
	
	            	                addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues);
	            	            }
            		    	} catch (Exception e) {
                        	    conn.rollback();
                        	    view.bottomPanel.setBackground(new Color(219, 40, 28));
                        	    view.statusLabel.setText("Error: " + e.getMessage());
                        	    e.printStackTrace();
                			}
            		    }
            		} else {
            			try {
                			possibleRecords = dao.showPossibleRecords(view,  record, user, selectedAttributeValues, conn);
            			} catch (Exception e) {
                    	    conn.rollback();
                    	    view.bottomPanel.setBackground(new Color(219, 40, 28));
                    	    view.statusLabel.setText("Error: " + e.getMessage());
                    	    e.printStackTrace();
						}
            			if (possibleRecords != null) {
                			System.out.println("possibleRecords not empty");
                		    PossibleRecordDialog dialog =
                		            new PossibleRecordDialog(view,
                		                    "Possible Existing Records",
                		                    possibleRecords);

                		    dialog.setModal(true);
                		    dialog.setVisible(true);
                		    
                		    PossibleRecord selected = dialog.getSelectedRecord();

                        	System.out.println("BEFORE INSERTOUT() selectedAttributeValues size is " + selectedAttributeValues.size());
                		    if (selected != null) {
                    		    selectedAttributeValues.clear();
                    		    System.out.println("selectedAttributeValues cleared in BEFORE INSERTOUT()!");
                    		    if(selected.getAttributes() != null) {

                        		    for(ItemAttribute attr : selected.getAttributes()) {
                            		    selectedAttributeValues.add(attr);
                        		    }
                    		    }
                		    	try {  
                		    		boolean outResult = dao.InsertOut(selected.getDt_id(), selected, record.getQty(), user, conn);
    	            		    	
    	            		    	if(outResult) {
    	            		    		conn.commit();
    	                    		    selectedAttributeValues.clear();
    	                    		    System.out.println("selectedAttributeValues cleared after clicking a possible record");
    	            	            	view.bottomPanel.setBackground(new Color(0, 100, 0));
    	            	            	view.statusLabel.setText("SUCCESS: " + view.scannerFieldTab2.getText());
    	
    	            	                addToLiveTable(String.valueOf(record.getDtId()), record.getBarcode(), view.type, user, qty, selectedAttributeValues);
    	            	            }
                		    	} catch (Exception e) {
                            	    conn.rollback();
                            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
                            	    view.statusLabel.setText("Error: " + e.getMessage());
                            	    e.printStackTrace();
                    			}
                		    }	
                		}
            		}
            	} catch (Exception e) {
            	    view.bottomPanel.setBackground(new Color(219, 40, 28));
            	    view.statusLabel.setText("Error: " + e.getMessage());
            	    e.printStackTrace();
				}
            }
        } 
        
        


        view.scannerFieldTab2.setText("");
        view.scannerFieldTab2.requestFocus();
        view.scannerFieldTab2.setText("");
        
    	Timer timer = new Timer(3000, e -> {
	    	view.bottomPanel.setBackground(null);
	    	view.statusLabel.setText(null);
    	});

		timer.setRepeats(false);
    	timer.start();
    }
    
    private int currentPanelIndex = 0;

    private final List<JPanel> listOfPanels = new ArrayList<>();

    private void scrollToPanel(int index) {

        if (index < 0 || index >= listOfPanels.size()) {
            return;
        }

        currentPanelIndex = index;

        JPanel panel = listOfPanels.get(index);

        JScrollBar bar = view.attributeButtonsContainer.getVerticalScrollBar();
        bar.setValue(panel.getY());
    }
    
    private void initActions() {


    	view.nextButton.addActionListener(e -> {

    	    if (currentPanelIndex < listOfPanels.size() - 1) {
    	        scrollToPanel(currentPanelIndex + 1);
    	    }

    	});
    	view.prevButton.addActionListener(e -> {

    	    if (currentPanelIndex > 0) {
    	        scrollToPanel(currentPanelIndex - 1);
    	    }

    	});
    	view.firstButton.addActionListener(e -> {
    	    scrollToPanel(0);
    	});
    	view.lastButton.addActionListener(e -> {
    	    scrollToPanel(listOfPanels.size() - 1);
    	});

    	
    	
    	
    	
    	
    	
    	
    	view.lock.addActionListener(e -> {
    		view.overlay.setVisible(true);
    		NotificationDialog passDialog = new NotificationDialog(view, "Lock Application", "Enter password:", true);
    		passDialog.setVisible(true);
            if(view.tab2.isSelected()) {
            	view.scannerFieldTab2.requestFocus();
            } else {
            	view.scannerFieldTab1.requestFocus();
            }
    	});

		Color bg = view.inputPanel.getBackground();
		
		view.okBtn.addActionListener(e -> {
			try {
				handleScanWithQty();
	            view.scannerFieldTab2.requestFocus();
			} catch (Exception e1) {
				e1.printStackTrace();
			}
		});
		
    	view.tab1.addActionListener(e -> {
    		updateTabButtonColors();
    		view.inputPanel.setBackground(bg);
            view.scannerFieldQty.setEnabled(false);
            view.scannerFieldQty.setValue(1);
            view.okBtn.setVisible(false);
            view.scannerFieldTab2.setVisible(false);
            view.scannerFieldTab1.setEnabled(true);
            view.scannerFieldTab2.setEnabled(false);
            view.scannerFieldTab1.setVisible(true);
            view.scannerFieldTab1.setText("");
            view.scannerFieldTab2.setText("");
        	view.statusLabel.setText("");
            view.okCheckBox.setVisible(false);
            view.chckLabel.setVisible(false);
            view.scannerFieldTab1.requestFocus();
            
            System.out.println("tab1 selecteds");
            InputMap im = view.scannerFieldTab1.getInputMap(JComponent.WHEN_FOCUSED);
            ActionMap am = view.scannerFieldTab1.getActionMap();

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "focusAttributebuttonsscannerFieldTab1");
            am.put("focusAttributebuttonsscannerFieldTab1", new AbstractAction() {
    			private static final long serialVersionUID = 1L;

    			@Override
                public void actionPerformed(ActionEvent e) {
                    view.scannerFieldTab1.setText("");
                    System.out.println("Scanner1 cleared");

                	view.generalButton.requestFocusInWindow();
                }
            });
    	});
    	
    	view.tab2.addActionListener(e -> {
    		updateTabButtonColors();
    		view.scannerFieldQty.setBackground(Color.WHITE);
            view.scannerFieldQty.setEnabled(true);
            view.scannerFieldQty.setValue(1);
            view.okBtn.setVisible(true);
            view.scannerFieldTab2.setVisible(true);
            view.scannerFieldTab1.setEnabled(false);
            view.scannerFieldTab2.setEnabled(true);
            view.scannerFieldTab1.setVisible(false);
            view.scannerFieldTab1.setText("");
            view.scannerFieldTab2.setText("");
        	view.statusLabel.setText("");
            view.okCheckBox.setVisible(true);
            view.chckLabel.setVisible(true);
            view.scannerFieldTab2.requestFocus();
            JRootPane root = SwingUtilities.getRootPane(view);
            System.out.println(root);
            
            System.out.println("tab2 selecteds");
            InputMap im = view.scannerFieldTab2.getInputMap(JComponent.WHEN_FOCUSED);
            ActionMap am = view.scannerFieldTab2.getActionMap();

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "focusAttributebuttonsscannerFieldTab2");

            am.put("focusAttributebuttonsscannerFieldTab2", new AbstractAction() {
    			private static final long serialVersionUID = 1L;

    			@Override
                public void actionPerformed(ActionEvent e) {
                    view.scannerFieldTab2.setText("");
                    System.out.println("Scanner2 cleared");

                	view.generalButton.requestFocusInWindow();
                }
            });
    	});
    	
    	view.scannerFieldTab2.getDocument().addDocumentListener(new DocumentListener() {

    	    @Override
    	    public void insertUpdate(DocumentEvent e) {
    	        updateButton();
    	    }

    	    @Override
    	    public void removeUpdate(DocumentEvent e) {
    	        updateButton();
    	    }

    	    @Override
    	    public void changedUpdate(DocumentEvent e) {
    	        updateButton();
    	    }

    	    private void updateButton() {
    	        view.okBtn.setBackground(Color.YELLOW);
    	    }
    	});
    	
        view.scannerFieldTab2.addActionListener(e -> {
        	System.out.println("Entered!");
        	try {
        		if(view.okCheckBox.isSelected()) {
                	System.out.println("view.okCheckBox.isSelected() -> " + view.okCheckBox.isSelected());
    				handleScanWithQty();
        		}
			} catch (Exception e1) {
				e1.printStackTrace();
			}
        });

        view.okCheckBox.addActionListener(e ->{
            view.scannerFieldTab2.requestFocus();
        });
    	

        
        


        
	        
        view.scannerFieldTab1.addActionListener(e -> {
        	try {
				handleScan();

		        if (view.table.getRowCount() > 0) {
		            // Highlight first row
		            view.table.setRowSelectionInterval(0, 0);

		            // Scroll to first row
		            Rectangle rect = view.table.getCellRect(0, 0, true);
		            view.table.scrollRectToVisible(rect);

		            // Give focus to the table (optional)
		            view.table.requestFocusInWindow();
		            if(view.tab1.isSelected()) {
		            	view.scannerFieldTab1.requestFocus();
		            } else {

		            	view.scannerFieldTab2.requestFocus();
		            }
		        }
			} catch (Exception e1) {
				e1.printStackTrace();
			}
        });

        view.scannerFieldTab2.addFocusListener(new FocusAdapter() {

            @Override
            public void focusLost(FocusEvent e) {
                view.scannerFieldTab2.setBackground(Color.RED);
            }

            @Override
            public void focusGained(FocusEvent e) {
                view.scannerFieldTab2.setBackground(new Color(140, 255, 117));
            }
        });

        view.scannerFieldTab1.addFocusListener(new FocusAdapter() {

            @Override
            public void focusLost(FocusEvent e) {
                view.scannerFieldTab1.setBackground(Color.RED);
            }

            @Override
            public void focusGained(FocusEvent e) {
                view.scannerFieldTab1.setBackground(new Color(140, 255, 117));
            }
        });



        view.inButton.addActionListener(e -> {
            view.inButton.setSelected(true);
            view.scannerFieldTab1.setText("");
            view.scannerFieldTab2.setText("");
            updateModeButtonColors();
            if(view.tab1.isSelected()) {
            	view.scannerFieldTab1.requestFocus();
            } else {
            	view.scannerFieldTab2.requestFocus();
            }
            
        });

        view.outButton.addActionListener(e -> {
            view.outButton.setSelected(true);
            view.scannerFieldTab1.setText("");
            view.scannerFieldTab2.setText("");
            updateModeButtonColors();
            if(view.tab2.isSelected()) {
            	view.scannerFieldTab2.requestFocus();
            } else {
            	view.scannerFieldTab1.requestFocus();
            }
        });
        
        view.removeAttrBtn.addActionListener(e -> {
            selectedAttributes.clear();
            selectedAttributeValues.clear();
            loadAttributePanel(selectedAttributes, null); // refresh UI
            if(view.tab2.isSelected()) {
            	view.scannerFieldTab2.requestFocus();
            } else {
            	view.scannerFieldTab1.requestFocus();
            }
        });
        
        // =========================
        // OPEN ATTRIBUTE DIALOG (FIXED)
        // =========================
        view.addAttrBtn.addActionListener(e -> {

            try(Connection conn = DBConnection.createConnection()) {
            	
                List<AttributeValue> attributes = dao.getAttributes(conn);

                AttributeSelectionDialog dialog = new AttributeSelectionDialog(view, attributes, selectedAttributes);
                //has selectedAttributes to retain the already checked checkbox

                dialog.saveButton.addActionListener(ev -> {

                    selectedAttributes.clear();
                    selectedAttributeValues.clear();

                    for (Map.Entry<Integer, JCheckBox> entry : dialog.getCheckMap().entrySet()) {

                        if (entry.getValue().isSelected()) {

                            AttributeValue a = new AttributeValue();
                            a.setId(entry.getKey());
                            a.setName(entry.getValue().getText());

                            selectedAttributes.add(a);
                        }
                    }

                    dialog.dispose();

                    loadAttributePanel(selectedAttributes, attributes);
                });

                dialog.setVisible(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "Failed to load attributes!");
            }
        });

        updateModeButtonColors();
        if(view.tab2.isSelected()) {
        	view.scannerFieldTab2.requestFocus();
        } else {
        	view.scannerFieldTab1.requestFocus();
        }
    }
    

    private void clearShortcuts(JComponent root) {
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).clear();
        root.getActionMap().clear();
    }

    
    private void bindShortcut(JComponent root, Shortcut sc, AbstractButton button) {
      
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        int keyCode = KeyEvent.getExtendedKeyCodeForChar(sc.key);

        String actionKey = "action_" + sc.key + "_" + sc.shift + "_" + button.hashCode();

        KeyStroke ks = sc.shift
                ? KeyStroke.getKeyStroke(keyCode, InputEvent.SHIFT_DOWN_MASK)
                : KeyStroke.getKeyStroke(keyCode, 0);

        im.put(ks, actionKey);
        
        

        am.put(actionKey, new AbstractAction() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("[Shortcut] Triggered: " + sc.key +
                        " shift=" + sc.shift +
                        " -> " + button.getText());

                Component focus = KeyboardFocusManager
                        .getCurrentKeyboardFocusManager()
                        .getFocusOwner();

                if (focus instanceof JTextComponent) {
                    return; // Ignore shortcut while typing in a text component
                }

                System.out.println("[Shortcut] Triggered: " + sc.key);

                
                button.doClick();
            }
        });
    }
    
    
	private void loadAttributePanel(List<AttributeValue> selectedAttributes, List<AttributeValue> attributes) {
	
	    clearShortcuts(view.getRootPane());
	
	    int index = 0;
	
	    view.attributeContentPanel.removeAll();
	
	    Font attrFont = new Font("Segoe UI", Font.BOLD, 32);
	    Font valueFont = new Font("Segoe UI", Font.BOLD, 25);
	    System.out.println("selectedAttributes size is " + selectedAttributes.size());
	    for (AttributeValue attr : selectedAttributes) {
	
	        // ================= CARD =================
	
	        JPanel wrapper = new JPanel(new BorderLayout());

	        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
	
	        JPanel row = new JPanel(new BorderLayout(0, 0));
	        row.setBackground(new Color(191, 194, 199));
	        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
	
	
	        // ================= LEFT PANEL =================
	
	        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
	        leftPanel.setOpaque(false);

	        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
	        topPanel.setOpaque(false);
	        
	        JButton closeBtn = new JButton("X");
	        closeBtn.setFocusable(false);
	        closeBtn.setPreferredSize(new Dimension(40, 40));
	        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
	        closeBtn.setBackground(new Color(245, 245, 245));
	
	        closeBtn.addActionListener(e -> {
	
	            System.out.println("close clicked!");
	
	            this.selectedAttributes.remove(attr);
	
	            selectedAttributeValues.clear();
	
	            loadAttributePanel(selectedAttributes, attributes);
	
	        });
	
	        closeBtn.addMouseListener(new MouseAdapter() {
	
	            @Override
	            public void mouseEntered(MouseEvent e) {
	
	                closeBtn.setBackground(new Color(220, 53, 69));
	                closeBtn.setForeground(Color.WHITE);
	
	            }
	
	            @Override
	            public void mouseExited(MouseEvent e) {
	
	                closeBtn.setBackground(new Color(245, 245, 245));
	                closeBtn.setForeground(Color.BLACK);
	
	            }
	
	        });
	
	        JLabel attributeLabel = new JLabel(attr.getName() + ":");
	
	        attributeLabel.setFont(attrFont);
	        attributeLabel.setForeground(new Color(40, 40, 40));
	
	        leftPanel.add(closeBtn);
	        topPanel.add(closeBtn);
	        topPanel.add(attributeLabel);

//	        row.add(leftPanel, BorderLayout.WEST);
	        row.add(topPanel, BorderLayout.NORTH);
	
	        // ================= VALUES PANEL =================
	
	        JPanel valuesPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 5));
	        valuesPanel.setOpaque(false);
	
	        ButtonGroup group = new ButtonGroup();
	
	
	        try (Connection conn = DBConnection.createConnection()) {
	
	        	List<String> values = dao.getAttributeValues(attr.getId(), conn);
	            System.out.println("Done loading attribute values");
	            Collections.sort(values);
	            

		        // ================= TEXTBOX =================
		
		        if (values.contains("No Values")) {
		
		            System.out.println("No Values");
		
		            JTextField attrTextField = new JTextField(20);
		
		            attrTextField.setFont(new Font("Segoe UI", Font.BOLD, 20));
		
		            attrTextField.setPreferredSize(new Dimension(300, 45));
		
		            attrTextField.setBorder(
		                    BorderFactory.createCompoundBorder(
		                            BorderFactory.createLineBorder(new Color(180, 180, 180)),
		                            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
		            
		            selectedAttributeValues.stream()
		            .filter(a -> a.getId() == attr.getId())
		            .findFirst()
		            .ifPresent(a -> attrTextField.setText(a.getValue()));
		            

	                InputMap im = attrTextField.getInputMap(JComponent.WHEN_FOCUSED);
	                ActionMap am = attrTextField.getActionMap();

	                im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "focusScanner");

	                am.put("focusScanner", new AbstractAction() {
	                    /**
						 * 
						 */
						private static final long serialVersionUID = 1L;

						@Override
	                    public void actionPerformed(ActionEvent e) {

	                        if (view.tab1.isSelected()) {
			                    view.scannerFieldTab1.setText("");
	                            view.scannerFieldTab1.requestFocusInWindow();
	                        } else {
			                    view.scannerFieldTab2.setText("");
	                            view.scannerFieldTab2.requestFocusInWindow();
	                        }
	                    }
	                });
		
		            ItemAttribute itemAttr = new ItemAttribute();
		
		            attrTextField.addFocusListener(new FocusAdapter() {
		
		                @Override
		                public void focusLost(FocusEvent e) {
		
		                    String value = attrTextField.getText().trim();
		
		                    itemAttr.setId(attr.getId());
		                    itemAttr.setName(attr.getName());
		                    itemAttr.setValue(value);
		
		                    selectedAttributeValues.removeIf(a -> a.getId() == itemAttr.getId());
		
		                    if (!value.isEmpty()) {
		                        selectedAttributeValues.add(itemAttr);
		                    }
		
		                    System.out.println("selectedAttributeValues: " + selectedAttributeValues);
		                }
		
		            });
		
		            valuesPanel.add(attrTextField);
		
		        } else {
			        // ================= BUTTONS =================
				            	
	            	if (values.size() > 10) {

	            	    JButton btn = new JButton("Choose " + attr.getName());

	            	    btn.setFont(valueFont);
	            	    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	            	    btn.setFocusable(true);
	            	    btn.setPreferredSize(new Dimension(240, 70));

	            	    btn.addActionListener(e -> {

	            	    	AttributeButtonsDialog dialog =
	            	    	        new AttributeButtonsDialog(view, attr.getName(), values, btn.getText(), value -> {

	            	                    ItemAttribute itemAttr = new ItemAttribute();
	            	                    itemAttr.setId(attr.getId());
	            	                    itemAttr.setName(attr.getName());
	            	                    itemAttr.setValue(value);

	            	                    selectedAttributeValues.removeIf(a -> a.getId() == attr.getId());
	            	                    selectedAttributeValues.add(itemAttr);

	            	                    btn.setText(value);
	            	                });

	            	    	dialog.setVisible(true);

	            	    });

	            	    valuesPanel.add(btn);

	            	} else {

	            	    for (String val : values) {

	            	        Shortcut sc = shortcutPool.get(index++);

	            	        AttributeButton btn = new AttributeButton(sc.key, val);
	            	        
	            	        boolean isSelected = selectedAttributeValues.stream()
	            	                .anyMatch(a ->
	            	                    a.getId() == attr.getId() &&
	            	                    a.getValue().equals(val)
	            	                );
	            	        
	            	        System.out.println(
	            	        	    "AttrId=" + attr.getId()
	            	        	    + ", Button=" + val
	            	        	    + ", isSelected=" + isSelected
	            	        	);
			                
			                view.generalButton = btn;
			
			                btn.setFont(valueFont);
			
			                btn.setFocusable(true);
			
			                btn.setPreferredSize(new Dimension(240, 110));
			
			                btn.setBackground(Color.BLACK);
			
			                btn.setContentAreaFilled(true);
			
			                Color defaultBg = btn.getBackground();
			
//				                bindShortcut(SwingUtilities.getRootPane(view.attributeContentPanel), sc, btn);
			                bindShortcut(SwingUtilities.getRootPane(view), sc, btn);
			                
			                InputMap im = btn.getInputMap(JComponent.WHEN_FOCUSED);
			                ActionMap am = btn.getActionMap();

			                im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "focusScanner");

			                am.put("focusScanner", new AbstractAction() {
			                    /**
								 * 
								 */
								private static final long serialVersionUID = 1L;

								@Override
			                    public void actionPerformed(ActionEvent e) {

			                        if (view.tab1.isSelected()) {
					                    view.scannerFieldTab1.setText("");
			                            view.scannerFieldTab1.requestFocusInWindow();
			                        } else {
					                    view.scannerFieldTab2.setText("");
			                            view.scannerFieldTab2.requestFocusInWindow();
			                        }
			                    }
			                });
			
			                ItemAttribute itemAttr = new ItemAttribute();
			                
			                btn.addItemListener(e -> {
			
			                    if (btn.isSelected()) {
			
			                        itemAttr.setId(attr.getId());
			                        itemAttr.setName(attr.getName());
			                        itemAttr.setValue(val);

			                        selectedAttributeValues.removeIf(a -> a.getId() == attr.getId());
			                        selectedAttributeValues.add(itemAttr);
			                        btn.setForeground(Color.BLACK);
			                        btn.setBackground(new Color(255, 242, 0));
			
			                    } else {
			
			                        selectedAttributeValues.removeIf(item -> item.getId() == attr.getId());
			                        btn.setForeground(Color.BLACK);
			                        btn.setBackground(defaultBg);
			
			                    }

		                        
			                    if (view.tab1.isSelected()) {
			
			                        view.scannerFieldTab1.setText("");
			                        view.scannerFieldTab1.setText("");
			
			                    } else {
			
			                        view.scannerFieldTab2.setText("");
			                        view.scannerFieldTab2.setText("");
			
			                    }
			
			                });


	            	        btn.setSelected(isSelected);
			
//			                btn.getItemListeners()[0].itemStateChanged(null);
			
			                group.add(btn);

	            	        valuesPanel.add(btn);

	            	        //for navigation buttons
	            			SwingUtilities.invokeLater(() -> {
	            			    btn.requestFocusInWindow();
	            			    btn.scrollRectToVisible(btn.getBounds());
	            			});
	            	    }
	            	} 
		        }
	            
	
	        } catch (SQLException e1) {
	
	            e1.printStackTrace();
	
	        }
	
	
	        row.add(valuesPanel, BorderLayout.CENTER);
	
	        wrapper.add(row);
	        listOfPanels.add(wrapper);
	        view.attributeContentPanel.add(wrapper);
	
	    }
	    
	
	    view.attributeContentPanel.revalidate();
	
	    view.attributeContentPanel.repaint();
	
	    if (view.tab2.isSelected()) {
	
	        view.scannerFieldTab2.requestFocus();
	
	    } else {
	
	        view.scannerFieldTab1.requestFocus();
	
	    }

	
	}


    private void updateModeButtonColors() {

        if (view.inButton.isSelected()) {
            view.inButton.setBackground(new Color(8,145,59));
            view.inButton.setForeground(Color.WHITE);

            view.outButton.setBackground(new Color(240, 240, 240));
            view.outButton.setForeground(Color.BLACK);
        }

        if (view.outButton.isSelected()) {
            view.outButton.setBackground(new Color(186,0,18));
            view.outButton.setForeground(Color.WHITE);

            view.inButton.setBackground(new Color(240, 240, 240));
            view.inButton.setForeground(Color.BLACK);
        }
        if(view.tab2.isSelected()) {
        	view.scannerFieldTab2.requestFocus();
        } else {
        	view.scannerFieldTab1.requestFocus();
        }
    }
    
    
    private void updateTabButtonColors() {
        
        if (view.tab1.isSelected()) {
            view.tab1.setBackground(new Color(222, 224, 229));
            view.tab1.setForeground(Color.BLACK);
            view.tab1.setBorderPainted(true);
            view.tab1.setContentAreaFilled(true);

            view.tab2.setBackground(new Color(195, 197, 201));
            view.tab2.setForeground(new Color(162, 164, 168));
            view.tab2.setBorderPainted(false);
            view.tab2.setContentAreaFilled(false);
        }

        if (view.tab2.isSelected()) {
            view.tab2.setBackground(new Color(222, 224, 229));
            view.tab2.setForeground(Color.BLACK);
            view.tab2.setBorderPainted(true);
            view.tab2.setContentAreaFilled(true);

            view.tab1.setBackground(new Color(195, 197, 201));
            view.tab1.setForeground(new Color(162, 164, 168));
            view.tab1.setBorderPainted(false);
            view.tab1.setContentAreaFilled(false);
        }
        if(view.tab2.isSelected()) {
        	view.scannerFieldTab2.requestFocus();
        } else {
        	view.scannerFieldTab1.requestFocus();
        }
    }

}