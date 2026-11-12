package pc.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;
import java.util.logging.Logger;

import pc.common.model.DistributionMessage;
import pc.common.model.enums.EncodingType;
import pc.common.protocol.PacketBuilder;
import pc.common.protocol.ProtocolHeader;
import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;

public class BroadcastSender  extends Thread {
	
	private static final String BROADCAST_IP = "255.255.255.255";
	private static final int BROADCAST_PORT = 9876;
	
	private static final Logger logger = Logger.getLogger(BroadcastSender.class.getName());
	
	private final ServerState state;
	private final List<SensorSource> sources;
	
	public BroadcastSender(ServerState state, List<SensorSource> sources) {
		this.state = state;
		this.sources = sources;
	}
	
	@Override
	public void run() {
		try (DatagramSocket socket = new DatagramSocket()) {
			socket.setBroadcast(true);
			InetAddress broadcastAddress = InetAddress.getByName(BROADCAST_IP);
			
			while (!Thread.interrupted()) {
				if (state.isActive()) {
					try {
						sendBroadcast(socket, broadcastAddress);
						
					} catch (Exception e) {
						logger.warning("Failed to send broadcast: " + e.getMessage());
					}
					
				}
				
				Thread.sleep(1000 / state.getFreqHz());
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch(Exception e) {
			logger.severe("Error in BroadcastSender: " + e.getMessage());
		}
	}
	
	private void sendBroadcast(DatagramSocket socket, InetAddress address) throws Exception {
		EncodingType encoding = state.getEncoding();
		MessageSerializer serializer = SerializerFactory.getSerializer(encoding);
		
		DistributionMessage msg = new DistributionMessage(state.getServerId(), encoding, state.getServerIp(), state.getControlPort());
		
		for (SensorSource source : sources) {
			msg.addVariable(source.read());
		}
		
		ProtocolHeader header = new ProtocolHeader(msg.getType(), encoding, state.getServerId(), state.getControlPort());
		
		String payload = serializer.serialize(msg);
		byte[] data = PacketBuilder.build(header, payload);
		
		DatagramPacket packet = new DatagramPacket(data, data.length, address, BROADCAST_PORT);
		socket.send(packet);
		
		logger.info("[Server " + state.getServerId() + "] Broadcast sent: " + msg);
	}
}
