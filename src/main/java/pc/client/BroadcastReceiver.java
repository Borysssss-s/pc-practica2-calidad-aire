package pc.client;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.logging.Logger;

import pc.common.model.DistributionMessage;
import pc.common.model.enums.EncodingType;
import pc.common.protocol.PacketParser;
import pc.common.protocol.ProtocolHeader;
import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;
import pc.common.validation.XMLValidator;

public class BroadcastReceiver extends Thread {
	
	private static final int BROADCAST_PORT = 9876;
	private static final int BUFFER_SIZE = 4096;
	private static final String DATA_DIR = "data/";
	
	private static final Logger logger = Logger.getLogger(BroadcastReceiver.class.getName());
	
	private final XMLValidator validator;
	
	public BroadcastReceiver() throws Exception {
		this.validator = new XMLValidator();
	}
	
	@Override
	public void run() {
		try (DatagramSocket socket = new DatagramSocket(BROADCAST_PORT)) {
			socket.setBroadcast(true);
			logger.info("[Client] Listening for broadcast on port " + BROADCAST_PORT);
			
			while (!Thread.interrupted()) {
				byte[]  buf = new byte[BUFFER_SIZE];
				DatagramPacket packet = new DatagramPacket(buf, buf.length);
				socket.receive(packet);
				
				handlePacket(packet);
			}
			
		} catch (Exception e) {
			logger.severe("Error in BroadcastReceiver: " + e.getMessage());
		}
	}
	
	private void handlePacket(DatagramPacket packet) {
		try {
			PacketParser parser = PacketParser.parse(packet.getData(), packet.getLength());
			ProtocolHeader header = parser.getHeader();
			String payload = parser.getPayload();
			
			saveToFile(payload, header.getEncoding(), header.getServerId());
			
			if (header.getEncoding() == EncodingType.XML) {
				if (!validator.validateDistribution(payload)) {
					logger.warning("Distribution message XML validation failed");
					return;
				}
			}
			
			MessageSerializer serializer = SerializerFactory.getSerializer(header.getEncoding());
			DistributionMessage msg = (DistributionMessage) serializer.deserialize(payload, DistributionMessage.class);
			
			System.out.println("\n--- Server " + msg.getServerId() + " [" + header.getEncoding() + "] ---");
			msg.getVariables().forEach(v -> System.out.println(" " + v));
			
		} catch (Exception e) {
			logger.severe("Error handling broadcast packet: " + e.getMessage());
		}
	}
	
	private void saveToFile(String payload, EncodingType encoding, int serverId) {
		String ext = encoding == EncodingType.XML ? ".xml" : ".json";
		String filename = DATA_DIR + "client_srv" + serverId + "_" + System.currentTimeMillis() + ext;
		
		try {
			new File(DATA_DIR).mkdirs();
			try (FileWriter fw = new FileWriter(filename)) {
				fw.write(payload);
			}
		} catch (IOException e) {
			logger.warning("Could not save broadcast message to file: " + e.getMessage());
		}
	}
}

