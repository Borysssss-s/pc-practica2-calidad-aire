package pc.common.serialization;

import pc.common.model.enums.EncodingType;

public class SerializerFactory {
	
	private static final XMLSerializer xmlSerializer = new XMLSerializer();
	private static final JSONSerializer jsonSerializer = new JSONSerializer();
	
	public static MessageSerializer getSerializer(EncodingType encoding) {
		switch (encoding) {
		case XML: return xmlSerializer;
		case JSON: return jsonSerializer;
		default: throw new IllegalArgumentException("Unknown encoding: " + encoding);
		}
	}
}
