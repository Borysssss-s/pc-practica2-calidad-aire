package pc.common.model;

import pc.common.model.enums.EncodingType;
import pc.common.model.enums.MessageType;

public class ControlResponse extends Message {
	
	private boolean success;
	private String description;
	
	public ControlResponse(int serverId, EncodingType encoding, boolean success, String description) {
		super(MessageType.RESP, serverId, encoding);
		
		this.success = success;
		this.description = description;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	@Override
	public String toString() {
		return "ControlResponse [" + (success ? "OK" : "FAIL") + "] " + description;
	}
}
