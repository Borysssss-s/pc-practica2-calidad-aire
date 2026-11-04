package pc.common.model;

public class SensorVariable {
	
	
	private String name;
	private double value;
	private String unit;
	
	public SensorVariable(String name, double value, String unit) {
		this.name = name;
		this.value = value;
		this.unit = unit;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setValue(double value) {
		this.value = value;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getName() {
		return name;
	}

	public double getValue() {
		return value;
	}

	public String getUnit() {
		return unit;
	}

	@Override
	public String toString() {
		return name + ":" + value + " " + unit;
	}
	
	
}
