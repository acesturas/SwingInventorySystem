package app.model;

import java.util.List;

public class Inventory {

    private long dtId;
    private String barcode; 
    private int qty;
    private List<ItemAttribute> attributes;
    
	public long getDtId() {
		return dtId;
	}
	public void setDtId(long dtId) {
		this.dtId = dtId;
	}
	public String getBarcode() {
		return barcode;
	}
	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}
	public int getQty() {
		return qty;
	}
	public void setQty(int qty) {
		this.qty = qty;
	}
	public List<ItemAttribute> getAttributes() {
		return attributes;
	}
	public void setAttributes(List<ItemAttribute> attributes) {
		this.attributes = attributes;
	}
}