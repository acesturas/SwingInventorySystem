package app.model;

import java.util.List;

public class LiveLog {

    private long dtId;
    private String barcode;
    private String type;
    private String createdBy;
    private String createdOn;
    private int qty;

    private List<LiveLogAttribute> attributes;

	public LiveLog(long dtId, String barcode, String type, String createdBy, String createdOn, int qty,
			List<LiveLogAttribute> attributes) {
		super();
		this.dtId = dtId;
		this.barcode = barcode;
		this.type = type;
		this.createdBy = createdBy;
		this.createdOn = createdOn;
		this.qty = qty;
		this.attributes = attributes;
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

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}


	public String getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(String createdOn) {
		this.createdOn = createdOn;
	}

	public int getQty() {
		return qty;
	}

	public void setQty(int qty) {
		this.qty = qty;
	}

	public List<LiveLogAttribute> getAttributes() {
		return attributes;
	}

	public void setAttributes(List<LiveLogAttribute> attributes) {
		this.attributes = attributes;
	}
    
    
}
