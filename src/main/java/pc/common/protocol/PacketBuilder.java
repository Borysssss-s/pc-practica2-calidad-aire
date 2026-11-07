package pc.common.protocol;

import java.nio.charset.StandardCharsets;

public class PacketBuilder {
	
	private static final String SEP = "\n";
	
	public static byte[] build(ProtocolHeader header, String payload) {
		String packet = header.serialize() + SEP + payload;
		return packet.getBytes(StandardCharsets.UTF_8);
	}
	
	public static String extractPayload(byte[] data) {
		String packet = new String(data, StandardCharsets.UTF_8);
		int sep = packet.indexOf(SEP);
		
		if (sep == -1) {
			throw new IllegalArgumentException("Malformed package: separator not found");
		}
		
		return packet.substring(sep + 1);
	}
	
	public static ProtocolHeader extractHeader(byte[] data) {
		String packet = new String(data, StandardCharsets.UTF_8);
		int sep = packet.indexOf(SEP);
		
		if (sep == -1) {
			throw new IllegalArgumentException("Malformed package: separator not found");
		}
		
		return ProtocolHeader.deserialize(packet.substring(0, sep));
	}
}
