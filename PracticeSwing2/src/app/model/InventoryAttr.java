package app.model;

public class InventoryAttr {

    private int dtId;
    private String attrCd;
    private String barcode;
    private String attrValue;
    
	public int getDtId() {
		return dtId;
	}
	public void setDtId(int dtId) {
		this.dtId = dtId;
	}
	public String getAttrCd() {
		return attrCd;
	}
	public void setAttrCd(String attrCd) {
		this.attrCd = attrCd;
	}
	public String getBarcode() {
		return barcode;
	}
	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}
	public String getAttrValue() {
		return attrValue;
	}
	public void setAttrValue(String attrValue) {
		this.attrValue = attrValue;
	}
    
}