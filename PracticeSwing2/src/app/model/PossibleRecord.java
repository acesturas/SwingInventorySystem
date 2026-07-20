package app.model;

import java.util.List;

public class PossibleRecord {
	

	private int dt_id;
	private String barcode;
	private List<ItemAttribute> attributes;
	
	public int getDt_id() {
		return dt_id;
	}
	public void setDt_id(int dt_id) {
		this.dt_id = dt_id;
	}
	public String getBarcode() {
		return barcode;
	}
	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}
	public List<ItemAttribute> getAttributes() {
		return attributes;
	}
	public void setAttributes(List<ItemAttribute> attributes) {
		this.attributes = attributes;
	}
	@Override
	public String toString() {
		return "PossibleRecord [dt_id=" + dt_id + ", barcode=" + barcode + ", attributes=" + attributes + "]";
	}
	
	
	
	
	
}
