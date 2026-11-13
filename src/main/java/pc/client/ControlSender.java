package pc.client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketTimeoutException;
import java.net.InetAddress;

import java.util.Map;
import java.util.logging.Logger;

import org.xml.sax.SAXException;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;

import pc.common.protocol.PacketBuilder;
import pc.common.protocol.PacketParser;
import pc.common.protocol.ProtocolHeader;

import pc.common.serialization.MessageSerializer;
import pc.common.serialization.SerializerFactory;
import pc.common.storage.MessageStore;
import pc.common.validation.XMLValidator;

public class ControlSender {
	
	private static final int BUFFER_SIZE = 4096;
	private static final int TIMEOUT_MS = 5000;
	private static final Logger logger = Logger.getLogger(ControlSender.class.getName());
	
	private final String clientIp;
	private final EncodingType encoding;
	private final XMLValidator validator;
	
	private final String clientId;
	
	public ControlSender(String clientIp, EncodingType encoding, String clientId) throws SAXException {
		this.clientIp = clientIp;
		this.encoding = encoding;
		this.validator = new XMLValidator();
		this.clientId = clientId;
	}
	
	public ControlResponse send(String serverIp, int serverPort, int serverId, ControlType controlType, Map<String, String> parameters) {
		try (DatagramSocket socket = new DatagramSocket()) {
			socket.setSoTimeout(TIMEOUT_MS);
			
			ControlMessage msg = new ControlMessage(serverId, encoding, controlType, clientIp, socket.getLocalPort());
			parameters.forEach(msg::addParameter);
			
			MessageSerializer serializer = SerializerFactory.getSerializer(encoding);
			ProtocolHeader header = new ProtocolHeader(msg.getType(), encoding, serverId, serverPort);
			String payload = serializer.serialize(msg);
			byte[] data = PacketBuilder.build(header, payload);
			
			DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIp), serverPort);
			socket.send(packet);
			
			logger.info("[Client] Control sent to server " + serverId + ": " + controlType);
			
			byte[] buf = new byte[BUFFER_SIZE];
			DatagramPacket response = new DatagramPacket(buf, buf.length);
			socket.receive(response);
			
			PacketParser parser = PacketParser.parse(response.getData(), response.getLength());
			ProtocolHeader replyHeader = parser.getHeader();
			String replyPayload = parser.getPayload();
			
			MessageStore.save("client" + clientId + "_resp_srv" + serverId, replyPayload, replyHeader.getEncoding());
			
			if (replyHeader.getEncoding() == EncodingType.XML && !validator.validateResponse(replyPayload)) {
				logger.warning("Control response XML validation failed");
				return new ControlResponse(serverId, encoding, false, "Invalid response: XML validation failed");
			}
			
			MessageSerializer respSerial = SerializerFactory.getSerializer(replyHeader.getEncoding());
			ControlResponse resp = (ControlResponse) respSerial.deserialize(replyPayload, ControlResponse.class);
			
			logger.info("[Client] Response received: " + resp);
			return resp;
			
		} catch (SocketTimeoutException e) {
			logger.warning("Control response timeout for server " + serverId);
			return new ControlResponse(serverId, encoding, false, "Timeout: no response from server");
		} catch (Exception e) {
			logger.severe("Error sending control message: " + e.getMessage());
			return new ControlResponse(serverId, encoding, false, "Error: " + e.getMessage());
		}
	}
}
