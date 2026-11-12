package pc.server;

import java.io.FileWriter;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.logging.Logger;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.enums.EncodingType;
import pc.common.protocol.PacketBuilder;
import pc.common.protocol.PacketParser;
import pc.common.protocol.ProtocolHeader;
import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;
import pc.common.validation.XMLValidator;

public class ControlReceiver extends Thread {
	
	private static final int BUFFER_SIZE = 4096;
	private static final String DATA_DIR = "data/";
	
	private static final Logger logger = Logger.getLogger(ControlReceiver.class.getName());
	
	private final ServerState state;
	private final XMLValidator validator;
	
	public ControlReceiver(ServerState state) throws Exception {
		this.state = state;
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
			byte[] data = packet.getData();
			PacketParser parser = PacketParser.parse(packet.getData(), packet.getLength());
			
			ProtocolHeader header = parser.getHeader();
			String payload = parser.getPayload();
			
			saveToFile(payload, header.getEncoding());
			
			if (header.getEncoding() == EncodingType.XML) {
				if (!validator.validateControl(payload)) {
					logger.warning("Control message XML validation failed");
					return;
				}
			}
			
			MessageSerializer serializer = SerializerFactory.getSerializer(header.getEncoding());
			ControlMessage msg = (ControlMessage) serializer.deserialize(payload, ControlMessage.class);
			
			logger.info("[Server " + state.getServerId() + "] Control received: " + msg);
			
			ControlResponse response = processControl(msg);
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
					int freq = Integer.parseInt(msg.getParameters().get("freq"));
					state.setFreqHz(freq);
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Frequency changed to " + freq + " Hz");
				case TOGGLE_ACTIVE:
					state.setActive(!state.isActive());
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Server active: " + state.isActive());
				case CHANGE_UNITS:
					return new ControlResponse(state.getServerId(), state.getEncoding(), true, "Units change requested");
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
	
	private void saveToFile(String payload, EncodingType encoding) {
		String ext = encoding == EncodingType.XML ? ".xml" : ".json";
		String filename = DATA_DIR + "server" + state.getServerId() + "_ctrl_" + System.currentTimeMillis() + ext;
	
		try {
			new java.io.File(DATA_DIR).mkdirs();
			try (FileWriter fw = new FileWriter(filename)) {
				fw.write(payload);
			}
		} catch (IOException e) {
			logger.warning("Could not save control message to file: " + e.getMessage());
		}
	}
}
