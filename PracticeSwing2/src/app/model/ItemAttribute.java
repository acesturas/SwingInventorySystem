package app.model;

public class ItemAttribute {
	
	private int id;
	private String name;
	private String value;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	@Override
	public String toString() {
	    return "ItemAttribute{" +
	            "id=" + id +
	            ", name='" + name + '\'' +
	            ", value='" + value + '\'' +
	            '}';
	}

}
