package pc.common.serialization.xml;

public final class XMLParserConfig {
	
	private static volatile XMLParserType type = initialType();
	
	private XMLParserConfig() { }
	
	public static XMLParserType getType() {
		return type;
	}
	
	public static void setType(XMLParserType newType) {
		type = newType;
	}
	
	private static XMLParserType initialType() {
		String value = System.getProperty("pc.xmlParser", "DOM");
		return XMLParserType.valueOf(value.toUpperCase());
	}
}
