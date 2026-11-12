package pc.common.protocol;

import java.nio.charset.StandardCharsets;

public class PacketBuilder {
	
	private static final String SEP = "\n";
	
	public static byte[] build(ProtocolHeader header, String payload) {
		String packet = header.serialize() + SEP + payload;
		return packet.getBytes(StandardCharsets.UTF_8);
	}
	
}
