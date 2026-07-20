package app.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.view.MainView;

public class InventoryDAO {
		
	
	public String getUser(Connection conn) throws SQLException {
		
		String sql = "SELECT user_id from system_user";
		
		try(PreparedStatement ps = conn.prepareStatement(sql)){
			try(ResultSet rs = ps.executeQuery()){
				
				if(rs.next()) {
					System.out.println(rs.getString("user_id"));
					return rs.getString("user_id");
				} else {
					return "No user was set!";
				}
			}
		}	}
	

	public List<String> getAttributeValues(int attributeId, Connection conn) {

	    List<String> values = new ArrayList<>();
	    
        String sql = "SELECT value FROM attribute_values WHERE attr_table_id = ?";

	    try(PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setInt(1, attributeId);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            values.add(rs.getString("value"));
	        }
	        if (values.isEmpty()) {
	            values.add("No Values");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return values;
	}
	
	
	public List<AttributeValue> getAttributes(Connection conn) {

	    List<AttributeValue> list = new ArrayList<>();

	    String sql = "SELECT id, name FROM attribute_table";

	    try (
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {

	            AttributeValue a = new AttributeValue();
	            a.setId(rs.getInt("id"));
	            a.setName(rs.getString("name"));

	            list.add(a);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}
	
	
	public int inertInventory(Connection conn, String barcode, int qty) {
    	System.out.println("Inside inertInventory!");
		
		String insertNewInventory = "INSERT INTO inventory (barcode, qty) VALUES (?, ?)";
    	// 1.1. IF NOT, INSERT NEW
        try (PreparedStatement psinsertNewInventory = conn.prepareStatement(insertNewInventory)) {
            psinsertNewInventory.setString(1, barcode);
            psinsertNewInventory.setInt(2, qty);
            return psinsertNewInventory.executeUpdate();
        } catch (Exception e) {
        	e.printStackTrace();
		}
		return 0;
		
	}
	

    public boolean insertIN(Inventory record, String user, List<ItemAttribute> selectedAttributeValues, Connection conn) throws Exception {

    	StringBuilder sbAttrvalues = null;
    	StringBuilder sbAttrIds = null;
    	String stringAttrValues = null;
    	String stringAttrIds = null;
        String logId = generateLogId(conn);

        if(selectedAttributeValues.size() != 0) {
    		
	    	
	    	sbAttrvalues = new StringBuilder();
	    	for(ItemAttribute atttr : selectedAttributeValues) {
	        	sbAttrvalues.append(atttr.getValue());
	        	sbAttrvalues.append(",");
	    	}
	    	
	    	sbAttrIds = new StringBuilder();
	    	
	    	for(ItemAttribute atttr : selectedAttributeValues) {
	    		sbAttrIds.append(atttr.getId());
	    		sbAttrIds.append(",");
	    	}
	    

			stringAttrValues = sbAttrvalues.substring(0, sbAttrvalues.length() - 1);
			stringAttrIds = sbAttrIds.substring(0, sbAttrIds.length() - 1);
    	}
		
        try{

        	if(barcodeExist(record.getBarcode(), conn)) {
            	System.out.println("\nItem barcode is existing!		\nUpdating quantity!"); 
                System.out.println("Rows updated: " + updateInventory(conn, record.getQty(), record.getBarcode(), true)); 
                
                // 1. CHECK EXISTING ITEM
                if(findDtIdOfExactMatch(record, user, selectedAttributeValues, conn) > 0 ) {
//                    record.setDtId(getCurrentDtId(conn, record.getBarcode(), stringAttrIds, stringAttrValues));
                    record.setDtId(findDtIdOfExactMatch(record, user, selectedAttributeValues, conn));
                	System.out.println("\nUpdating item to inventory_dt");
                    // 2. UPDATE INVENTORY_DT
                	System.out.println("record.getDtId(): " + record.getDtId());
                    int updateInventoryDtSuccess = updateInventoryDt(conn, record.getDtId(), record.getBarcode(), record.getQty(), true);
                    System.out.println("Rows inserted: " + updateInventoryDtSuccess);
                } else {
                    record.setDtId(getNextDtId(conn));
                	System.out.println("\nInserting new item to inventory_dt");
                    // 2. INSERT NEW INVENTORY_DT
                	System.out.println("record.getDtId(): " + record.getDtId());
                    int insertInventoryDtSuccess = insertInventoryDt(conn, record.getDtId(), record.getBarcode(), record.getQty(), stringAttrValues, stringAttrIds);
                    System.out.println("Rows inserted: " + insertInventoryDtSuccess);
                    
                 // 4. INSERT TO INVENTORY_DT_ATTRIBUTE AND INVENTORY_DT_ATTR_LOGS
                    int i = 0;
                    System.out.println("\nInserting new record to inventory_dt_attribute and inventory_dt_attr_logs");
                    if(selectedAttributeValues.size() != 0) {
                    	for (ItemAttribute attr : selectedAttributeValues) {

                            if (insertInventoryDtAttribute(
                                    conn,
                                    record.getDtId(),
                                    attr.getId(),
                                    record.getBarcode(),
                                    attr.getValue()) == 0)
                            	throw new Exception("Please contact programmer. ec001");

                            if (insertInventoryDtAttributeLogs(
                                    conn,
                                    logId,
                                    record.getBarcode(),
                                    attr.getId(),
                                    "IN",
                                    attr.getValue(),
                                    user) == 0)
                            	throw new Exception("Please contact programmer. ec002");
                            i++;
                        }
                    }
                    System.out.println("Rows inserted: " + i);
                }

        	} else {
                record.setDtId(getNextDtId(conn));
            	System.out.println("\nItem barcode does not exist!		\nInserting new itwm to inventory!"); 
                System.out.println("Inserted inventory rows: " + inertInventory(conn, record.getBarcode(), record.getQty()));

            	System.out.println("\nInserting new item to inventory_dt");
                System.out.println("Inserted inventory_dt rows: " + insertInventoryDt(conn, record.getDtId(), record.getBarcode(), record.getQty(), stringAttrValues, stringAttrIds));
                
                // 4. INSERT TO INVENTORY_DT_ATTRIBUTE AND INVENTORY_DT_ATTR_LOGS
                
                if(selectedAttributeValues.size() != 0) {

                    int i = 0;
                    System.out.println("\nInserting new record to inventory_dt_attribute and inventory_dt_attr_logs");
                    for (ItemAttribute attr : selectedAttributeValues) {

                        if (insertInventoryDtAttribute(
                                conn,
                                record.getDtId(),
                                attr.getId(),
                                record.getBarcode(),
                                attr.getValue()) == 0)
                        	throw new SQLException("Please contact programmer. ec003");

                        if (insertInventoryDtAttributeLogs(
                                conn,
                                logId,
                                record.getBarcode(),
                                attr.getId(),
                                "IN",
                                attr.getValue(),
                                user) == 0)
                        	throw new SQLException("Please contact programmer. ec004");
                        i++;
                    }
                    System.out.println("Rows inserted: " + i);
                }
                conn.commit();
            }
        	
            // 3. INSERT TO INVENTORY_LOGS
            try {
            	System.out.println("\nInserting new record to inventory_logs");
                System.out.println("Rows inserted: " + insertInventoryLogs(conn, logId, record.getBarcode(), "IN", user, record.getQty()));
            } catch (Exception e) {
            	e.printStackTrace();
				throw new SQLException("Please contact programmer. ec005");
			}

            // 5. RETURN SUCCESS, DONE NA!
            return true;

        } catch (Exception e) {
        	throw e;
        }
    }
    
    
    public boolean barcodeExist(String barcode, Connection conn) throws Exception {
    	
        String checkIfBarcodeExisting = """
        		SELECT * FROM inventory where barcode = ?
        		""";
        
        try(PreparedStatement pscheckIfBarcodeExisting = conn.prepareStatement(checkIfBarcodeExisting)){

        	pscheckIfBarcodeExisting.setString(1, barcode);
        	try(ResultSet rspscheckIfBarcodeExisting = pscheckIfBarcodeExisting.executeQuery()){
        		if(rspscheckIfBarcodeExisting.next()) {
        			return true;
        		}
        		return false;
        	}
        	
        } catch (Exception e) {
        	throw new SQLException("Please contact programmer. ec006");
		}
    }
    
    
    public boolean quantityValid(String barcode, int quantity, Connection conn) throws Exception {
    	
        String checkIfQtyValid = """
        		SELECT * FROM inventory where barcode = ? and qty >= ?
        		""";

        try(PreparedStatement pscheckIfQtyValid = conn.prepareStatement(checkIfQtyValid)){
        	
        	pscheckIfQtyValid.setString(1, barcode);
    		pscheckIfQtyValid.setInt(2, quantity);

    		try(ResultSet rspscheckIfQtyValid = pscheckIfQtyValid.executeQuery()){
        		if(rspscheckIfQtyValid.next()) {
        			return true;
        		}
                return false;
    		}
        	
        } catch (Exception e) {
        	throw new SQLException("Please contact programmer. ec007");
		}
        
    }
    
    
    public PossibleRecord getExactRecordByDtId(long dtid, int qty, Connection conn) {
    	PossibleRecord possibleRecord = new PossibleRecord();
    	List<ItemAttribute> listAttr = new ArrayList<ItemAttribute>();
    	
    	String findExactRecord = """
    			   	SELECT id.dt_id,
					       id.barcode,
					       GROUP_CONCAT(t.id ORDER BY t.id SEPARATOR ',') AS attr_codes,
					       GROUP_CONCAT(t.name ORDER BY t.id SEPARATOR ',') AS attr_names,
					       GROUP_CONCAT(d.attr_value ORDER BY t.id SEPARATOR ',') AS attr_values
					  FROM inventory_dt id
					  LEFT JOIN inventory_dt_attribute d
					    ON id.dt_id = d.dt_id
					  LEFT JOIN attribute_table t
					    ON d.attr_code = t.id
					 WHERE id.qty >= ?
					   AND id.dt_id = ?
					 GROUP BY id.dt_id,
					          id.barcode
    			""";
    	
    	try(PreparedStatement psfindExactRecord = conn.prepareStatement(findExactRecord)){

    		psfindExactRecord.setInt(1, qty);
    		psfindExactRecord.setLong(2, dtid);
    		try(ResultSet rspsfindExactRecord = psfindExactRecord.executeQuery()){
    			
    			if(rspsfindExactRecord.next()) {
        			possibleRecord.setDt_id((int) dtid);
        			System.out.println("rspsfindExactRecord.getString(\"barcode\"): " + rspsfindExactRecord.getString("barcode"));
        			possibleRecord.setBarcode(rspsfindExactRecord.getString("barcode"));
        			
        			if(rspsfindExactRecord.getString("attr_codes") != null) {

            			String attr_codes = rspsfindExactRecord.getString("attr_codes");
            			String attr_names = rspsfindExactRecord.getString("attr_names");
            			String attr_values = rspsfindExactRecord.getString("attr_values");

            			List<String> attrCodesList = Arrays.asList(attr_codes.split(","));
            			List<String> attrNamesList = Arrays.asList(attr_names.split(","));
            			List<String> attrValuesList = Arrays.asList(attr_values.split(","));
            			
            			for(int i = 0; i < attrCodesList.size(); i++) {
            				ItemAttribute attr = new ItemAttribute();

            				System.out.println(Integer.parseInt(attrCodesList.get(i)));
            				System.out.println(attrValuesList.get(i));
            				
            				attr.setId(Integer.parseInt(attrCodesList.get(i)));
            				attr.setName(attrNamesList.get(i));
            				attr.setValue(attrValuesList.get(i));
            				
            				listAttr.add(attr);
            			}
        			}
        			
        			possibleRecord.setAttributes(listAttr);
        			
        			return possibleRecord;
    			}
    		}
    		
    	} catch (Exception e) {
    		e.printStackTrace();
		}
    	
    	return possibleRecord;
    }
    
    
    public int findDtIdOfExactMatch(Inventory record, String user, List<ItemAttribute> selectedAttributeValues, Connection conn) {
    	
    	int exactMatchDtId = 0;
		String stringAttrIds = null;
		String stringAttrValues = null;
    	
    	
    	String checkExactItem = null;
    	    	
    	if(selectedAttributeValues.size() == 0) {
    		System.out.println("findDtIdOfExactMatch selectedAttributeValues.size() == 0 -> " + selectedAttributeValues.size());
        	checkExactItem = """
        				SELECT id.dt_id,
    					       id.barcode,
    					       GROUP_CONCAT(t.id ORDER BY t.id SEPARATOR ',') AS attr_ids,
    					       GROUP_CONCAT(t.name ORDER BY t.id SEPARATOR ',') AS attr_names,
    					       GROUP_CONCAT(d.attr_value ORDER BY t.id SEPARATOR ',') AS attr_values
    					  FROM inventory_dt id
    					  LEFT JOIN inventory_dt_attribute d
    					    ON id.dt_id = d.dt_id
    					  LEFT JOIN attribute_table t
    					    ON d.attr_code = t.id
    					 WHERE id.qty > 0
    					   AND id.barcode = ?
    					   and d.dt_id IS null
    					 GROUP BY id.dt_id,
    					          id.barcode
        			""";
    	} else {
    		System.out.println("findDtIdOfExactMatch selectedAttributeValues.size() != 0");
//    		maglagay din sa query sa baba ng qty, para yung mapipili lang is yung valid yung qty
        	checkExactItem = """
        			select dt_id
    				  from inventory_dt_attribute
    				 WHERE barcode = ?
    				 GROUP BY barcode, dt_id
    				HAVING GROUP_CONCAT(CONCAT(attr_code) ORDER BY attr_code SEPARATOR ',') = ?
    				   AND GROUP_CONCAT(CONCAT(attr_value) ORDER BY attr_code SEPARATOR ',') = ?
        			""";
    	}
    	
    	
    	try(PreparedStatement pscheckExactItem = conn.prepareStatement(checkExactItem)){


    		pscheckExactItem.setString(1, record.getBarcode());
    		
        	if(selectedAttributeValues.size() != 0) {
    			StringBuilder attrIds = new StringBuilder();
        		for(ItemAttribute itemAttr : selectedAttributeValues) {
        			attrIds.append(itemAttr.getId());
        			attrIds.append(",");
        		}
    			StringBuilder attrValues = new StringBuilder();
        		for(ItemAttribute itemAttr : selectedAttributeValues) {
        			attrValues.append(itemAttr.getValue());
        			attrValues.append(",");
        		}

        		stringAttrIds = attrIds.substring(0, attrIds.length() - 1);
        		stringAttrValues = attrValues.substring(0, attrValues.length() - 1);

        		System.out.println("stringAttrIds: " + stringAttrIds);
        		System.out.println("stringAttrValues: " + stringAttrValues);

        		pscheckExactItem.setString(2, stringAttrIds);
        		pscheckExactItem.setString(3, stringAttrValues);
        	}
    		
    		System.out.println(pscheckExactItem);
    		
    		try(ResultSet rspscheckExactItem = pscheckExactItem.executeQuery()){
    			
    			if(rspscheckExactItem.next()) {
    				System.out.println("Result dtId: " + rspscheckExactItem.getInt(1));
    				exactMatchDtId = rspscheckExactItem.getInt("dt_id");
    				record.setDtId(exactMatchDtId);
    			}
    			
    			return exactMatchDtId;
    		}
    	} catch (Exception e) {
    		
		}
		return 0;
    }
    
    
    public List<PossibleRecord> findAllInventoryByBarcodeAndQty(String barcode, int quantity, Connection conn) throws Exception {
    	String checkItemWithAttributesIfExistingAnywhere = """
				SELECT *
				FROM (
				    SELECT
				        d.DT_ID,
				        d.BARCODE,
				        GROUP_CONCAT(t.ID ORDER BY t.ID SEPARATOR ',') AS ATTR_IDS,
				        GROUP_CONCAT(t.NAME ORDER BY t.ID SEPARATOR ',') AS ATTR_NAMES,
				        GROUP_CONCAT(d.ATTR_VALUE ORDER BY t.ID SEPARATOR ',') AS ATTR_VALUES
				    FROM inventory_dt_attribute d,
				         attribute_table t
				    WHERE d.ATTR_CODE = t.ID
				      AND d.DT_ID IN (
				            SELECT c.DT_ID
				            FROM inventory a,
				                 inventory_dt b,
				                 inventory_dt_attribute c
				            WHERE a.BARCODE = b.BARCODE
				              AND a.BARCODE = c.BARCODE
				              AND b.BARCODE = c.BARCODE
				              AND b.DT_ID = c.DT_ID
				              AND a.QTY >= ?
				              AND a.BARCODE = ?
				      )
				    GROUP BY d.DT_ID, d.BARCODE
				) x
				where attr_values like ?
				GROUP BY x.BARCODE, x.ATTR_VALUES
    		""";
    	

        try(PreparedStatement pscheckItemWithAttributesIfExistingAnywhere = conn.prepareStatement(checkItemWithAttributesIfExistingAnywhere)){
        	
			int index = 1;
			List<PossibleRecord> possibleRecords = new ArrayList<>();
			
        	pscheckItemWithAttributesIfExistingAnywhere.setInt(index++, quantity);
        	pscheckItemWithAttributesIfExistingAnywhere.setString(index++, barcode);
        	pscheckItemWithAttributesIfExistingAnywhere.setString(index++, "%");
        	
	        
	        System.out.println("pscheckItemWithAttributesIfExistingAnywhere: " + pscheckItemWithAttributesIfExistingAnywhere);
	        
	        try(ResultSet rspscheckItemWithAttributesIfExistingAnywhere = pscheckItemWithAttributesIfExistingAnywhere.executeQuery()){
	        	
	        	if (!rspscheckItemWithAttributesIfExistingAnywhere.next()) {
	                throw new SQLException("Not Enough Inventory");
	            }

				do {
					System.out.println("Exists somewhere!");

					PossibleRecord pRecord = new PossibleRecord();
					pRecord.setDt_id(rspscheckItemWithAttributesIfExistingAnywhere.getInt("dt_id"));
					pRecord.setBarcode(rspscheckItemWithAttributesIfExistingAnywhere.getString("barcode"));
					
					if(rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_IDS") != null) {

						String attr_ids = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_IDS");
						List<String> list_attr_ids = Arrays.asList(attr_ids.split(","));
						
						String attr_names = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_NAMES");
						List<String> list_attr_names = Arrays.asList(attr_names.split(","));
						
						String attr_values = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_VALUES");
						List<String> list_attr_values = Arrays.asList(attr_values.split(","));


						List<ItemAttribute> attrList = new ArrayList<>();

						for (int i = 0; i < list_attr_ids.size(); i++) {

						    ItemAttribute attr = new ItemAttribute();

						    attr.setId(Integer.parseInt(list_attr_ids.get(i)));
						    attr.setName(list_attr_names.get(i));
						    attr.setValue(list_attr_values.get(i));

						    attrList.add(attr);
						}
						pRecord.setAttributes(attrList);
					}
					
					possibleRecords.add(pRecord);
					
				} while(rspscheckItemWithAttributesIfExistingAnywhere.next());
				
				return possibleRecords;
	        }
	        
        }
    }
    
    
    public List<PossibleRecord> findInventory(String barcode, int quantity, List<ItemAttribute> selectedAttributeValues, Connection conn) throws Exception {
    	
        String checkItemWithAttributesIfExistingAnywhere = null;
        
//        boolean isNull;

        if(selectedAttributeValues.size() != 0) {
//        	isNull = false;
        	System.out.println("selectedAttributeValues size is not 0");
            System.out.println("selectedAttributeValues.size(): " + selectedAttributeValues.size());
            
            
            checkItemWithAttributesIfExistingAnywhere = """
					SELECT *
						FROM (
						    SELECT
						        d.DT_ID,
						        d.BARCODE,
						        GROUP_CONCAT(t.ID ORDER BY t.ID SEPARATOR ',') AS ATTR_IDS,
						        GROUP_CONCAT(t.NAME ORDER BY t.ID SEPARATOR ',') AS ATTR_NAMES,
						        GROUP_CONCAT(d.ATTR_VALUE ORDER BY t.ID SEPARATOR ',') AS ATTR_VALUES
						    FROM inventory_dt_attribute d,
						         attribute_table t
						    WHERE d.ATTR_CODE = t.ID
						      AND d.DT_ID IN (
						            SELECT c.DT_ID
						            FROM inventory a,
						                 inventory_dt b,
						                 inventory_dt_attribute c
						            WHERE a.BARCODE = b.BARCODE
						              AND a.BARCODE = c.BARCODE
						              AND b.BARCODE = c.BARCODE
						              AND b.DT_ID = c.DT_ID
						              AND a.QTY >= ?
						              AND a.BARCODE = ?
						      )
						    GROUP BY d.DT_ID, d.BARCODE
						) x
						where attr_values like ?
						GROUP BY x.BARCODE, x.ATTR_VALUES
            		""";
        	 
        } else {
//        	isNull = true;
        	System.out.println("selectedAttributeValues size is 0");
            checkItemWithAttributesIfExistingAnywhere = """
					  		SELECT id.dt_id,
							       id.barcode,
							       GROUP_CONCAT(t.id ORDER BY t.id SEPARATOR ',') AS attr_ids,
							       GROUP_CONCAT(t.name ORDER BY t.id SEPARATOR ',') AS attr_names,
							       GROUP_CONCAT(d.attr_value ORDER BY t.id SEPARATOR ',') AS attr_values
							  FROM inventory_dt id
							  LEFT JOIN inventory_dt_attribute d
							    ON id.dt_id = d.dt_id
							  LEFT JOIN attribute_table t
							    ON d.attr_code = t.id
							 WHERE id.qty >= ?
							   AND id.barcode = ?
							   and d.dt_id IS null
							 GROUP BY id.dt_id,
							          id.barcode
            		""";
        }
        
        try(PreparedStatement pscheckItemWithAttributesIfExistingAnywhere = conn.prepareStatement(checkItemWithAttributesIfExistingAnywhere)){
        	
			int index = 1;
			List<PossibleRecord> possibleRecords = new ArrayList<>();
			
        	pscheckItemWithAttributesIfExistingAnywhere.setInt(index++, quantity);
        	pscheckItemWithAttributesIfExistingAnywhere.setString(index++, barcode);
        	
	        if(selectedAttributeValues.size() != 0) {

		    	StringBuilder sbAttrvalues = new StringBuilder();		    	
		    	for(ItemAttribute atttr : selectedAttributeValues) {
		        	sbAttrvalues.append(atttr.getValue());
		        	sbAttrvalues.append(",");
		    	}
		    	
				String stringAttrValues = sbAttrvalues.substring(0, sbAttrvalues.length() - 1);
				
			    pscheckItemWithAttributesIfExistingAnywhere.setString(index++, stringAttrValues+"%");
	        }
	        
	        System.out.println("pscheckItemWithAttributesIfExistingAnywhere: " + pscheckItemWithAttributesIfExistingAnywhere);
	        
	        try(ResultSet rspscheckItemWithAttributesIfExistingAnywhere = pscheckItemWithAttributesIfExistingAnywhere.executeQuery()){
	        	
	        	if (!rspscheckItemWithAttributesIfExistingAnywhere.next()) {
//	        		if(isNull) {
//	        			return findAllInventoryByBarcodeAndQty(barcode, quantity, conn);
//	        		} else {
//		                throw new SQLException("Not Enough Inventory");
//	        		}

        			return findAllInventoryByBarcodeAndQty(barcode, quantity, conn);
	            }

				do {
					System.out.println("Exists somewhere!");

					PossibleRecord pRecord = new PossibleRecord();
					pRecord.setDt_id(rspscheckItemWithAttributesIfExistingAnywhere.getInt("dt_id"));
					pRecord.setBarcode(rspscheckItemWithAttributesIfExistingAnywhere.getString("barcode"));
					
					if(rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_IDS") != null) {

						String attr_ids = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_IDS");
						List<String> list_attr_ids = Arrays.asList(attr_ids.split(","));
						
						String attr_names = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_NAMES");
						List<String> list_attr_names = Arrays.asList(attr_names.split(","));
						
						String attr_values = rspscheckItemWithAttributesIfExistingAnywhere.getString("ATTR_VALUES");
						List<String> list_attr_values = Arrays.asList(attr_values.split(","));


						List<ItemAttribute> attrList = new ArrayList<>();

						for (int i = 0; i < list_attr_ids.size(); i++) {

						    ItemAttribute attr = new ItemAttribute();

						    attr.setId(Integer.parseInt(list_attr_ids.get(i)));
						    attr.setName(list_attr_names.get(i));
						    attr.setValue(list_attr_values.get(i));

						    attrList.add(attr);
						}
						pRecord.setAttributes(attrList);
					}
					
					possibleRecords.add(pRecord);
					
				} while(rspscheckItemWithAttributesIfExistingAnywhere.next());
				
				return possibleRecords;
	        }
	        
        }
        
    }

    
    public List<PossibleRecord> showPossibleRecords(MainView view, Inventory record, String user, List<ItemAttribute> selectedAttributeValues, Connection conn) throws Exception {

        System.out.println("Inside showPossibleRecords");
        
        try {
            //check if existing sa inventory, if hindi error na not exist
            if(!barcodeExist(record.getBarcode(), conn)) {
            	throw new SQLException("Inventory not exist!");
            }
            System.out.println("barcode ok");
        } catch (Exception e) {
//        	e.printStackTrace();
        	throw new SQLException(e.getMessage());
		}
        
        try {
            //check if may laman pa sa inventory, if hindi error na negative qty
            if(!quantityValid(record.getBarcode(), record.getQty(), conn)) {
            	throw new SQLException("Not enough Inventory!");
            }
            System.out.println("quantity ok");
        } catch (Exception e) {
//        	e.printStackTrace();
        	throw new SQLException(e.getMessage());
		}

        List<PossibleRecord> possibleRecords = findInventory(record.getBarcode(), record.getQty(), selectedAttributeValues, conn);

        return possibleRecords;
        
    }
    
    
    public int updateInventory(Connection conn, int qty, String barcode, boolean operation) throws SQLException {
		System.out.println("Inside updateInventory");
    	
    	String op = null;
    	if(operation) {
    		op = "+";
    	} else {
    		op = "-";
    	}
    	
        String update = "UPDATE inventory SET qty = qty " + op + " ? WHERE barcode = ?";

        try(PreparedStatement psupdate = conn.prepareStatement(update)){

        	psupdate.setInt(1, qty);
        	psupdate.setString(2, barcode);

        	System.out.println("psupdate: " + psupdate);
        	
			return psupdate.executeUpdate();
        }
    }
    
    
    public int updateInventoryDt(Connection conn, long dtId, String barcode, int qty, boolean operation) throws Exception {
    	
    	int psupdateInventoryDtSuccess = 0;
    	
    	String op = operation ? "+" : "-";
    	
        String updateInventoryDt = "UPDATE inventory_dt SET qty = qty " + op + " ? WHERE dt_id = ? AND barcode = ? AND qty >= ?";
        
		try(PreparedStatement psupdateInventoryDt = conn.prepareStatement(updateInventoryDt)){
			System.out.println("Updating qty in inventory_dt table");
			psupdateInventoryDt.setInt(1, qty);
			psupdateInventoryDt.setLong(2, dtId);
			psupdateInventoryDt.setString(3, barcode);
			if(operation) {
				psupdateInventoryDt.setInt(4, 0);
			} else {
				psupdateInventoryDt.setInt(4, qty);
			}
			
			System.out.println("psupdateInventoryDt: \n" + psupdateInventoryDt);
			
			psupdateInventoryDtSuccess = psupdateInventoryDt.executeUpdate();
			
			if(psupdateInventoryDtSuccess > 0) {
				System.out.println("Update of inventory_dt successful!");
			} else {
				System.out.println("Update of inventory_dt failed!");
				throw new SQLException("Please contact programmer. ec008");
			}
			return psupdateInventoryDtSuccess;
		} catch (Exception e) {
    		e.printStackTrace();
    		throw e;
		}
    	
    }

    
    public int insertInventoryDt(Connection conn, long dtId, String barcode, int qty, String attr_values, String attr_ids) throws SQLException {

        String insertInventoryDt = "INSERT INTO inventory_dt (dt_id, barcode, qty) VALUES (?, ?, ?)";
              
        try(PreparedStatement psinsertInventoryDt = conn.prepareStatement(insertInventoryDt)){
        	psinsertInventoryDt.setLong(1, dtId);
        	psinsertInventoryDt.setString(2, barcode);
        	psinsertInventoryDt.setInt(3, qty);
        	int psinsertInventoryDtSuccess = psinsertInventoryDt.executeUpdate();
        	
    		if(psinsertInventoryDtSuccess > 0) {
    			System.out.println("Inventory Dt insert successful!");
    		} else {
    			System.out.println("Inventory Dt insert failed!");
    		}

			return psinsertInventoryDtSuccess;
        } catch (Exception e) {
    		e.printStackTrace();
		}
		return 0;
    }
    
    
    public int insertInventoryLogs(Connection conn, String logId, String barcode, String type, String user, int qty) throws SQLException {
        String insertInventoryLogs = "INSERT INTO inventory_logs (log_id, barcode, inv_type, created_by, created_on, qty) VALUES (?, ?, ?, ?, NOW(), ?)";
        
        try(PreparedStatement psinsertInventoryLogs = conn.prepareStatement(insertInventoryLogs)){
        	psinsertInventoryLogs.setString(1, logId);
        	psinsertInventoryLogs.setString(2, barcode);
        	psinsertInventoryLogs.setString(3, type);
        	psinsertInventoryLogs.setString(4, user);
        	psinsertInventoryLogs.setInt(5, qty);
        	int psinsertInventoryLogsSuccess = psinsertInventoryLogs.executeUpdate();
        	
    		if(psinsertInventoryLogsSuccess > 0) {
    			System.out.println("Inventory Logs insert successful!");
    		} else {
    			System.out.println("Inventory Logs insert failed!");
    		}

			return psinsertInventoryLogsSuccess;
        }    	
    }
    
    
    public int insertInventoryDtAttribute(Connection conn, long dtId, int attr_code, String barcode, String attr_value) throws Exception {
        String insertInventoryDtAttribute = "INSERT INTO inventory_dt_attribute (dt_id, attr_code, barcode, attr_value) VALUES (?, ?, ?, ?)";
        
        try(PreparedStatement psinsertInventoryDtAttribute = conn.prepareStatement(insertInventoryDtAttribute)){

        	psinsertInventoryDtAttribute.setLong(1, dtId);
        	psinsertInventoryDtAttribute.setInt(2, attr_code);
        	psinsertInventoryDtAttribute.setString(3, barcode);
        	psinsertInventoryDtAttribute.setString(4, attr_value);
        	try {

            	int psinsertInventoryDtAttributeSuccess = psinsertInventoryDtAttribute.executeUpdate();
            	
        		if(psinsertInventoryDtAttributeSuccess > 0) {
        			System.out.println("Inventory Dt Attribute insert successful!");
        		} else {
        			System.out.println("Inventory Dt Attribute insert failed!");
        		}

    			return psinsertInventoryDtAttributeSuccess;
        	} catch (Exception e) {
//        		e.printStackTrace();
        		throw new Exception("Please contact programmer. ec0010");
			}
        	
        }
    	
    }
    
    
    public int insertInventoryDtAttributeLogs(Connection conn, String logId, String barcode, int attr_id, String type, String attr_value, String user) throws SQLException {
        String insertInventoryDtAttributeLogs = "INSERT INTO inventory_dt_attr_logs (log_id, barcode, attr_id, type, attr_value, created_by, created_on) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        
        try(PreparedStatement psinsertInventoryDtAttributeLogs = conn.prepareStatement(insertInventoryDtAttributeLogs)){
        	psinsertInventoryDtAttributeLogs.setString(1, logId);
        	psinsertInventoryDtAttributeLogs.setString(2, barcode);
        	psinsertInventoryDtAttributeLogs.setInt(3, attr_id);
        	psinsertInventoryDtAttributeLogs.setString(4, type);
        	psinsertInventoryDtAttributeLogs.setString(5, attr_value);
        	psinsertInventoryDtAttributeLogs.setString(6, user);
        	int insertInventoryDtAttributeLogsSuccess = psinsertInventoryDtAttributeLogs.executeUpdate();
        	
    		if(insertInventoryDtAttributeLogsSuccess > 0) {
    			System.out.println("Inventory Dt Attribute Logs insert successful!");
    		} else {
    			System.out.println("Inventory Dt Attribute Logs insert failed!");
    		}

			return insertInventoryDtAttributeLogsSuccess;
        }
    	
    }


    public boolean InsertOut(long dtId, PossibleRecord possibleRecord, int quantity, String user, Connection conn) throws Exception {

        String logId = generateLogId(conn);

        if (updateInventory(conn, quantity, possibleRecord.getBarcode(), false) == 0) {
        	throw new SQLException("Please contact programmer. ec0011");
        }

		
        if (updateInventoryDt(conn, dtId, possibleRecord.getBarcode(), quantity, false) == 0)
        	throw new SQLException("Please contact programmer. ec009");

        if (insertInventoryLogs(conn, logId, possibleRecord.getBarcode(), "OUT", user, quantity) == 0)
        	throw new SQLException("Please contact programmer. ec010");
        
        if(possibleRecord.getAttributes() != null) {
            for (ItemAttribute attr : possibleRecord.getAttributes()) {

                if (insertInventoryDtAttributeLogs(
                        conn,
                        logId,
                        possibleRecord.getBarcode(),
                        attr.getId(),
                        "OUT",
                        attr.getValue(),
                        user) == 0)
                	throw new SQLException("Please contact programmer. ec011");
            }
        }


        return true;
        
    }

    
    public long getNextDtId(Connection conn) {

        String sql = "SELECT COALESCE(MAX(dt_id), 0) FROM inventory_dt";

        long nextId = 1;
        
        try(PreparedStatement stmt = conn.prepareStatement(sql);
        		ResultSet rs = stmt.executeQuery();
        		){
        	
            if (rs.next()) {
                nextId = rs.getLong(1) + 1;
            }

            return nextId;
        } catch (Exception e) {
        	e.printStackTrace();
		}
        return nextId;

    }

    
    public String generateLogId(Connection conn) throws Exception {

        String today = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

        String sql = """
            SELECT COALESCE(MAX(log_id), CONCAT(?, '0000000000'))
            FROM inventory_logs
            WHERE log_id LIKE ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, today);
            ps.setString(2, today + "%");

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String maxId = rs.getString(1);

                    long sequence = Long.parseLong(maxId.substring(8));
                    sequence++;

                    return today + String.format("%010d", sequence);
                }
            }
        }

        return today + "0000000001";
    }

    
}