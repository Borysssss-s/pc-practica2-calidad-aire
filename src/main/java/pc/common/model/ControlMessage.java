package pc.common.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;
import pc.common.model.enums.MessageType;

public class ControlMessage extends Message {
	
	private ControlType controlType;
	private Map<String, String> parameters;
	private String clientIp;
	private int clientPort;
	
	private String requestId;
	
	public ControlMessage(int serverId, EncodingType encoding, ControlType controlType, String clientIp, int clientPort) {
		super(MessageType.CTRL, serverId, encoding);
		
		this.controlType = controlType;
		this.parameters = new HashMap<>();
		this.clientIp = clientIp;
		this.clientPort = clientPort;
		
		this.requestId = UUID.randomUUID().toString();
	}

	public ControlType getControlType() {
		return controlType;
	}

	public void setControlType(ControlType controlType) {
		this.controlType = controlType;
	}

	public Map<String, String> getParameters() {
		return Collections.unmodifiableMap(parameters);
	}

	public void setParameters(Map<String, String> parameters) {
		this.parameters = parameters;
	}

	public String getClientIp() {
		return clientIp;
	}

	public void setClientIp(String clientIp) {
		this.clientIp = clientIp;
	}

	public int getClientPort() {
		return clientPort;
	}

	public void setClientPort(int clientPort) {
		this.clientPort = clientPort;
	}
	
	public void addParameter(String key, String value) {
		this.parameters.put(key, value);
	}
	
	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	@Override
	public String toString() {
		return "ControlMessage [" + controlType + "] id=" + requestId.substring(0, 8) +  " from " + clientIp + ":" + clientPort + " params=" + parameters;
	}
}
