package pc.common.model;

import pc.common.model.enums.MessageType;
import pc.common.model.enums.EncodingType;

public abstract class Message {
	
	private MessageType type;
	private int serverId;
	private long timestamp;
	private EncodingType encoding;
	
	public Message(MessageType type, int serverId, EncodingType encoding) {
		this.type = type;
		this.serverId = serverId;
		this.encoding = encoding;
		this.timestamp = System.currentTimeMillis();
	}

	public MessageType getType() {
		return type;
	}

	public void setType(MessageType type) {
		this.type = type;
	}

	public int getServerId() {
		return serverId;
	}

	public void setServerId(int serverId) {
		this.serverId = serverId;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}

	public EncodingType getEncoding() {
		return encoding;
	}

	public void setEncoding(EncodingType encoding) {
		this.encoding = encoding;
	}
	
	
}
