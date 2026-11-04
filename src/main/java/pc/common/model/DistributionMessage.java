package pc.common.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pc.common.model.enums.EncodingType;
import pc.common.model.enums.MessageType;

public class DistributionMessage extends Message {
	
	
	private List<SensorVariable> variables;
	private String serverIp;
	private int controlPort;
	
	public DistributionMessage(int serverId, EncodingType encoding, String serverIp, int controlPort) {
		super(MessageType.DIST, serverId, encoding);
		this.variables = new ArrayList<>();
		this.serverIp = serverIp;
		this.controlPort = controlPort;
	}

	public List<SensorVariable> getVariables() {
		return Collections.unmodifiableList(variables);
	}

	public void setVariables(List<SensorVariable> variables) {
		this.variables = variables;
	}

	public String getServerIp() {
		return serverIp;
	}

	public void setServerIp(String serverIp) {
		this.serverIp = serverIp;
	}

	public int getControlPort() {
		return controlPort;
	}

	public void setControlPort(int controlPort) {
		this.controlPort = controlPort;
	}
	
	public void addVariable(SensorVariable variable) {
		this.variables.add(variable);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("Server ").append(getServerId()).append("[").append(getEncoding()).append("] ");
		
		for (SensorVariable v : variables) {
			sb.append("\n ").append(v.toString());
		}
		
		return sb.toString();
	}
}
