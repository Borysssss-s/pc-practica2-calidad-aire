package pc.common.protocol;

import pc.common.model.enums.EncodingType;
import pc.common.model.enums.MessageType;

public class ProtocolHeader {

	private static final String MAGIC = "P2";
	private static final String SEP = "|";
	
	private MessageType type;
	private EncodingType encoding;
	private int serverId;
	private int serverPort;
	private long timestamp;
	
	public ProtocolHeader(MessageType type, EncodingType encoding, int serverId, int serverPort) {
		this.type = type;
		this.encoding = encoding;
		this.serverId = serverId;
		this.serverPort = serverPort;
		this.timestamp = System.currentTimeMillis();
	}
	
	public String serialize() {
		return MAGIC 						+ SEP +
			   "TYPE=" 		+ type 			+ SEP +
			   "ENC=" 		+ encoding 		+ SEP +
			   "SRV=" 		+ serverId 		+ SEP +
			   "SRVPORT=" 	+ serverPort 	+ SEP +
			   "TS=" 		+ timestamp;
	}
	
	public static ProtocolHeader deserialize(String raw) {
		String[] parts = raw.split("\\" + SEP);
		MessageType  type 		= MessageType.valueOf(parts[1].split("=")[1]);
		EncodingType encoding 	= EncodingType.valueOf(parts[2].split("=")[1]);
		int 		 serverId 	= Integer.valueOf(parts[3].split("=")[1]);
		int 		 serverPort 	= Integer.valueOf(parts[4].split("=")[1]);
		long 		 timestamp 	= Long.parseLong(parts[5].split("=")[1]);
		
		ProtocolHeader header = new ProtocolHeader(type, encoding, serverId, serverPort);
		header.setTimestamp(timestamp);
		return header;
	}

	public MessageType getType() {
		return type;
	}

	public EncodingType getEncoding() {
		return encoding;
	}

	public int getServerId() {
		return serverId;
	}

	public int getServerPort() {
		return serverPort;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
	
	@Override
    public String toString() { 
		return serialize(); 
	}
	
}
