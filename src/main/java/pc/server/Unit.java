package pc.server;

public enum Unit {
	
	DEG_C("degC", Dimension.TEMPERATURE, 1.0, 0.0),
	DEG_F("degF", Dimension.TEMPERATURE, 5.0 / 9.0, -32.0 * 5.0 / 9.0),
	KELVIN("K", Dimension.TEMPERATURE, 1.0, -273.15),
	
	HPA("hPa", Dimension.PRESSURE, 1.0, 0.0),
	KPA("kPa", Dimension.PRESSURE, 10.0, 0.0),
	MMHG("mmHg", Dimension.PRESSURE, 1.33322, 0.0),
	
	UG_M3("ug/m3", Dimension.CONCENTRATION, 1.0, 0.0),
	MG_M3("mg/m3", Dimension.CONCENTRATION, 1000.0, 0.0),
	
	KM_H("km/h", Dimension.SPEED, 1.0, 0.0),
	M_S("m/s", Dimension.SPEED, 3.6, 0.0),
	KNOT("kn", Dimension.SPEED, 1.852, 0.0),
	
	PERCENT("%", Dimension.RATIO, 1.0, 0.0);
	
	public enum Dimension { 
		TEMPERATURE,
		PRESSURE,
		CONCENTRATION,
		SPEED,
		RATIO
	}
	
	private final String symbol;
	private final Dimension dimension;
	private final double factor;
	private final double offset;
	
	Unit(String symbol, Dimension dimension, double factor, double offset) {
		this.symbol = symbol;
		this.dimension = dimension;
		this.factor = factor;
		this.offset = offset;
	}

	public String getSymbol() {
		return symbol;
	}

	public Dimension getDimension() {
		return dimension;
	}
	
	public double toBase(double value) {
		return value * this.factor + this.offset;
	}
	
	public double fromBase(double baseValue) {
		return (baseValue - this.offset) / this.factor;
	}
	
	public double convertTo(double value, Unit target) {
		if (target.dimension != this.dimension) {
			throw new IllegalArgumentException("Cannot convert " + symbol + " to " + target.symbol);
		}
		
		return target.fromBase(toBase(value));
	}
	
	public static Unit fromSymbol(String symbol) {
		for (Unit unit : values()) {
			if (unit.symbol.equalsIgnoreCase(symbol)) {
				return unit;
			}
		}
		
		throw new IllegalArgumentException("Unknown unit: " + symbol);
	}
}
