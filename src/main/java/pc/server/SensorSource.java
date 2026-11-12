package pc.server;

import java.util.Random;

import pc.common.model.SensorVariable;

public class SensorSource {
	
	private static final Random random = new Random();
	
	private final String name;
	private final String unit;
	private final double min;
	private final double max;
	
	public SensorSource(String name, String unit, double min, double max) {
		this.name = name;
		this.unit = unit;
		this.min = min;
		this.max = max;
	}
	
	public SensorVariable read() {
		double value = min + random.nextDouble() * (max - min);
		double rounded = Math.round(value * 100.0) / 100.0;
		return new SensorVariable(name, rounded, unit);
	}
}
