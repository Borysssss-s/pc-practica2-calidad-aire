package pc.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.enums.EncodingType;
import pc.common.protocol.PacketBuilder;
import pc.common.protocol.PacketParser;
import pc.common.protocol.ProtocolHeader;
import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;
import pc.common.storage.MessageStore;
import pc.common.validation.XMLValidator;

public class ControlReceiver extends Thread {
	
	private static final int BUFFER_SIZE = 4096;
	private static final int CACHE_SIZE = 100;
	private static final double DROP_RATE = Double.parseDouble(System.getProperty("pc.dropRate", "0"));
	private static final Logger logger = Logger.getLogger(ControlReceiver.class.getName());
	private final Random random = new Random();
	
	private final Map<String, ControlResponse> responseCache = new LinkedHashMap<String, ControlResponse>() {
		
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, ControlResponse> eldest) {
			return size() > CACHE_SIZE;
		}
	};
	
	private final ServerState state;
	private final List<SensorSource> sources;
	private final XMLValidator validator;
	
	public ControlReceiver(ServerState state, List<SensorSource> sources) throws Exception {
		this.state = state;
		this.sources = sources;
		this.validator = new XMLValidator();
	}
	
	@Override
	public void run() {
		try (DatagramSocket socket = new DatagramSocket(state.getControlPort())) {
			logger.info("[Server " + state.getServerId() + "] Listening for control messages on port " + state.getControlPort());
			
			while (!Thread.interrupted()) {
				byte[] buf = new byte[BUFFER_SIZE];
				DatagramPacket packet = new DatagramPacket(buf, buf.length);
				socket.receive(packet);
				
				handlePacket(socket, packet);
			}
			
		} catch (Exception e) {
			logger.severe("Error in ControlReceiver: " + e.getMessage());
		}
	}
	
	private void handlePacket(DatagramSocket socket, DatagramPacket packet) {
		try {
			if (simulateLoss()) {
				logger.warning("[Server " + state.getServerId() + "] Simulated loss of incoming control");
				return;
			}
			
			PacketParser parser = PacketParser.parse(packet.getData(), packet.getLength());
			
			ProtocolHeader header = parser.getHeader();
			String payload = parser.getPayload();
			
			MessageStore.save("server" + state.getServerId() + "_ctrl", payload, header.getEncoding());
			
			if (header.getEncoding() == EncodingType.XML) {
				if (!validator.validateControl(payload)) {
					logger.warning("Control message XML validation failed");
					sendResponse(socket, packet, new ControlResponse(state.getServerId(), state.getEncoding(), false, "Invalid control message: XML validation failed"));
					return;
				}
				logger.info("[Server " + state.getServerId() + "] Control XML message validated successfully");
			}
			
			MessageSerializer serializer = SerializerFactory.getSerializer(header.getEncoding());
			ControlMessage msg = (ControlMessage) serializer.deserialize(payload, ControlMessage.class);
			
			logger.info("[Server " + state.getServerId() + "] Control received: " + msg);
			
			ControlResponse response = responseCache.get(msg.getRequestId());
			
			if (response != null) {
				logger.info("[Server " + state.getServerId() + "] Duplicate control, resending cached response");
			
			} else {
				response = processControl(msg);
				
				if (msg.getRequestId() != null) {
					responseCache.put(msg.getRequestId(), response);
				}
			}
			
			if (simulateLoss()) {
				logger.warning("[Server " + state.getServerId() + "] Simulated loss of response");
				return;
			}
			
			sendResponse(socket, packet, response);
			
		} catch (Exception e) {
			logger.severe("Error handling control packet: " + e.getMessage());
		}
	}
	
	private ControlResponse processControl(ControlMessage msg) {
		try {
			switch (msg.getControlType()) {
				case CHANGE_ENCODING:
					EncodingType enc = EncodingType.valueOf(msg.getParameters().get("encoding"));
					state.setEncoding(enc);
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Encoding changed to " + enc); 
				case CHANGE_FREQ:
					int freq;
					try {
						freq = Integer.parseInt(msg.getParameters().get("freq"));
						
					} catch (NumberFormatException e) {
						return new ControlResponse(state.getServerId(), state.getEncoding(), false, "Frequency must be an integer");
					}
					state.setFreqHz(freq);
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Frequency changed to " + freq + " Hz");
				case TOGGLE_ACTIVE:
					boolean nowActive = state.toggleActive();
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Server active: " + nowActive);
				case CHANGE_UNITS:
					return changeUnits(msg);
				default:
					return new ControlResponse(state.getServerId(), state.getEncoding(), false, "Unknown control type");
					
			}
		} catch (Exception e) {
			return new ControlResponse(state.getServerId(), state.getEncoding(), false, "Error processing control: " + e.getMessage());
		}
	}
	
	private void sendResponse(DatagramSocket socket, DatagramPacket request, ControlResponse response) throws Exception {
		EncodingType encoding = state.getEncoding();
		MessageSerializer serializer = SerializerFactory.getSerializer(encoding);
		
		ProtocolHeader header = new ProtocolHeader(response.getType(), encoding, state.getServerId(), state.getControlPort());
		String payload = serializer.serialize(response);
		byte[] data = PacketBuilder.build(header, payload);
		
		DatagramPacket packet = new DatagramPacket(data, data.length, request.getAddress(), request.getPort());
		socket.send(packet);
		
		logger.info("[Server " + state.getServerId() + "] Response sent: " + response);
	}
	
	private ControlResponse changeUnits(ControlMessage msg) {
		String variable = msg.getParameters().get("variable");
		String unitSymbol = msg.getParameters().get("unit");
		
		SensorSource source = findSource(variable);
		if (source == null) {
			return new ControlResponse(state.getServerId(), state.getEncoding(), false, "Unknown variable: " + variable);
		}
		
		Unit oldUnit = source.getCurrentUnit();
		Unit newUnit = Unit.fromSymbol(unitSymbol);
		source.setUnit(newUnit);
		
		return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Unit of " + source.getName() + " changed from " + oldUnit.getSymbol() + " to " + newUnit.getSymbol());
	}
	
	private SensorSource findSource(String name) {
		for (SensorSource source : sources) {
			if (source.getName().equalsIgnoreCase(name)) {
				return source;
			}
		}
		
		return null;
	}
	
	private boolean simulateLoss() {
		return DROP_RATE > 0 && random.nextDouble() < DROP_RATE;
	}
}
