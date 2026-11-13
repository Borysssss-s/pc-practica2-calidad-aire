package pc.server;

import java.util.Random;

import pc.common.model.SensorVariable;

public class SensorSource {
	
	private static final Random random = new Random();
	
	private final String name;
	private final Unit originalUnit;
	private final double min;
	private final double max;
	
	private volatile Unit currentUnit;
	
	public SensorSource(String name, Unit unit, double min, double max) {
		this.name = name;
		this.originalUnit = unit;
		this.min = min;
		this.max = max;
		this.currentUnit = unit;
	}
	
	public String getName() {
		return name;
	}

	public Unit getCurrentUnit() {
		return currentUnit;
	}
	
	public void setUnit(Unit newUnit) {
		if (newUnit.getDimension() != originalUnit.getDimension()) {
			throw new IllegalArgumentException("Cannot express " + name + " in " + newUnit.getSymbol());
		}
		this.currentUnit = newUnit;
	}
	
	public SensorVariable read() {
		Unit unit = currentUnit;
		
		double value = min + random.nextDouble() * (max - min);
		double converted = originalUnit.convertTo(value, unit);
		double rounded = Math.round(converted * 100.0) / 100.0;
		
		return new SensorVariable(name, rounded, unit.getSymbol());
	}
}
