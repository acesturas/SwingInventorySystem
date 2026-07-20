package app.model;

public class LiveLogAttribute {

    private long dtId;
    private String barcode;
    private String attrId;
    private String attrname;
    private String attrValue;

	public LiveLogAttribute(long dtId, String barcode, String attrId, String attrname, String attrValue) {
		super();
		this.dtId = dtId;
		this.barcode = barcode;
		this.attrId = attrId;
		this.attrname = attrname;
		this.attrValue = attrValue;
	}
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
	public String getAttrId() {
		return attrId;
	}
	public void setAttrId(String attrId) {
		this.attrId = attrId;
	}
	
	public String getAttrname() {
		return attrname;
	}
	public void setAttrname(String attrname) {
		this.attrname = attrname;
	}
	public String getAttrValue() {
		return attrValue;
	}
	public void setAttrValue(String attrValue) {
		this.attrValue = attrValue;
	}
    
    
}
