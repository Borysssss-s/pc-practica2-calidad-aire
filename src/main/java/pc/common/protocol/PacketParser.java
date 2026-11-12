package pc.common.protocol;

import java.nio.charset.StandardCharsets;

public class PacketParser {
	
	private static final String SEP = "\n";
	
	private ProtocolHeader header;
	private String payload;
	
	private PacketParser(ProtocolHeader header, String payload) {
		this.header = header;
		this.payload = payload;
	}
	
	public static PacketParser parse(byte[] data, int length) {
		String packet = new String(data, 0, length, StandardCharsets.UTF_8);
		int sep = packet.indexOf(SEP);
		
		if (sep == -1) {
			throw new IllegalArgumentException("Malformed package: separator not found");
		}
		
		ProtocolHeader header = ProtocolHeader.deserialize(packet.substring(0, sep));
		String payload = packet.substring(sep + 1);
		return new PacketParser(header, payload);
	}

	public ProtocolHeader getHeader() {
		return header;
	}

	public String getPayload() {
		return payload;
	}
	
	
}
