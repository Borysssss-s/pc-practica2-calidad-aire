package pc.server;

import pc.common.model.enums.EncodingType;

public class ServerState {
	
	private static final int MIN_FREQ_HZ = 1;
	public static final int MAX_FREQ_HZ = 10;
	
	private EncodingType encoding;
	private int freqHz;
	private boolean active;
	private String serverIp;
	private final int serverId;
	private final int controlPort;
	
	public ServerState(int serverId, int controlPort, String serverIp) {
		this.serverId = serverId;
		this.controlPort = controlPort;
		this.serverIp = serverIp;
		this.encoding = EncodingType.XML;
		this.freqHz = 1;
		this.active = true;
	}

	public synchronized EncodingType getEncoding() {
		return encoding;
	}

	public synchronized int getFreqHz() {
		return freqHz;
	}

	public synchronized boolean isActive() {
		return active;
	}

	public String getServerIp() {
		return serverIp;
	}

	public int getServerId() {
		return serverId;
	}

	public int getControlPort() {
		return controlPort;
	}
	

	public synchronized void setEncoding(EncodingType encoding) {
		this.encoding = encoding;
	}

	public synchronized void setFreqHz(int freqHz) {
		if (freqHz < MIN_FREQ_HZ || freqHz > MAX_FREQ_HZ) {
			throw new IllegalArgumentException("Frequency must be between " + MIN_FREQ_HZ + " and " + MAX_FREQ_HZ + " Hz.");
		}
		this.freqHz = freqHz;
	}

	public synchronized void setActive(boolean active) {
		this.active = active;
	}
	
	@Override
	public String toString() {
		return "Server " + serverId + " [" + encoding + "] " + freqHz + "Hz active=" + active;
	}
	
	public synchronized boolean toggleActive() {
	    active = !active;
	    return active;
	}
}
