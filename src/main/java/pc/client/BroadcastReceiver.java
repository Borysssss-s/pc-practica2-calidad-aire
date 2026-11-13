package pc.client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.logging.Logger;

import pc.common.model.DistributionMessage;
import pc.common.model.SensorVariable;
import pc.common.model.enums.EncodingType;
import pc.common.protocol.PacketParser;
import pc.common.protocol.ProtocolHeader;
import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;
import pc.common.serialization.xml.XMLParserConfig;
import pc.common.serialization.xml.XMLParserType;
import pc.common.storage.MessageStore;
import pc.common.validation.XMLValidator;

public class BroadcastReceiver extends Thread {
	
	private static final int BROADCAST_PORT = 9876;
	private static final int BUFFER_SIZE = 4096;
	
	private static final int MAX_PENDING = 50;
	
	private static final Logger logger = Logger.getLogger(BroadcastReceiver.class.getName());
	
	private final XMLValidator validator;
	
	private final String clientId;
	
	private final Object displayLock = new Object();
	private final Deque<String> pending = new ArrayDeque<>();
	private int dropped = 0;
	private boolean paused = false;
	
	public BroadcastReceiver(String clientId) throws Exception {
		this.clientId = clientId;
		this.validator = new XMLValidator();
	}
	
	@Override
	public void run() {
		try (DatagramSocket socket = new DatagramSocket(null)) {
			socket.setReuseAddress(true);
			socket.setBroadcast(true);
			socket.bind(new InetSocketAddress(BROADCAST_PORT));
			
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
			
			MessageStore.save("client" + clientId + "_srv" + header.getServerId(), payload, header.getEncoding());
			
			if (header.getEncoding() == EncodingType.XML) {
				if (!validator.validateDistribution(payload)) {
					logger.warning("Distribution message XML validation failed");
					return;
				}
			}
			
			XMLParserType parserUsed = XMLParserConfig.getType();
			
			MessageSerializer serializer = SerializerFactory.getSerializer(header.getEncoding());
			DistributionMessage msg = (DistributionMessage) serializer.deserialize(payload, DistributionMessage.class);
			
			display(format(msg, header.getEncoding(), parserUsed));
			
		} catch (Exception e) {
			logger.severe("Error handling broadcast packet: " + e.getMessage());
		}
	}
	
	public void pauseDisplay() {
		synchronized(displayLock) {
			paused = true;
		}
	}
	
	public void resumeDisplay() {
		synchronized(displayLock) {
			if (dropped > 0) {
			    System.out.println("\n--- " + dropped + " older frames not shown (saved in logs/) ---");
			    dropped = 0;
			}
			
			if (!pending.isEmpty()) {
				System.out.println("\n--- " + pending.size() + " frames received while menu was open ---");
				pending.forEach(System.out::println);
				pending.clear();
			}
			
			paused = false;
		}
	}
	
	private void display(String text) {
		synchronized(displayLock) {
			if (paused) {
				if (pending.size() >= MAX_PENDING) {
					pending.pollFirst();
					dropped++;
				}
				pending.addLast(text);
			} else {
				System.out.println(text);
			}
		}
	}
	
	private String format(DistributionMessage msg, EncodingType encoding, XMLParserType parser) {
		String label = encoding == EncodingType.XML ? "XML/" + parser + ", validated OK" : encoding.toString();
		
		StringBuilder sb = new StringBuilder();
		sb.append("\n--- Server ").append(msg.getServerId()).append(" [").append(label).append("] ---");
	    
		for (SensorVariable v : msg.getVariables()) {
	        sb.append("\n ").append(v);
	    }
	    return sb.toString();
	}
}

