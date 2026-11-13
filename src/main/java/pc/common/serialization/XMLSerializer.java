package pc.common.serialization;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.DistributionMessage;
import pc.common.model.Message;
import pc.common.model.SensorVariable;
import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;

public class XMLSerializer implements MessageSerializer {
	
	@Override
	public String serialize(Message message) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.newDocument();
			
			if (message instanceof DistributionMessage) {
				serializeDistribution(doc, (DistributionMessage) message);
			} else if (message instanceof ControlMessage) {
				serializeControl(doc, (ControlMessage) message);
			} else if (message instanceof ControlResponse) {
				serializeResponse(doc, (ControlResponse) message);
			}
			
			return docToString(doc);
			
		} catch (Exception e) {
			throw new RuntimeException("Error serializing to XML: " + e.getMessage());
		}
	}
	
	private void serializeDistribution(Document doc, DistributionMessage msg) {
		Element root = doc.createElement("distributionMessage");
		doc.appendChild(root);
		
		addElement(doc, root, "serverId", 	 String.valueOf(msg.getServerId()));
		addElement(doc, root, "serverIp",	 msg.getServerIp());
		addElement(doc, root, "controlPort", String.valueOf(msg.getControlPort()));
		addElement(doc, root, "timestamp",	 String.valueOf(msg.getTimestamp()));
		
		Element variables = doc.createElement("variables");
		root.appendChild(variables);
		
		for (SensorVariable v : msg.getVariables()) {
			Element variable = doc.createElement("variable");
			addElement(doc, variable, "name", 	v.getName());
			addElement(doc, variable, "value", 	String.valueOf(v.getValue()));
			addElement(doc, variable, "unit", 	v.getUnit());
			variables.appendChild(variable);
		}
	}
	
	private void serializeControl(Document doc, ControlMessage msg) {
		Element root = doc.createElement("controlMessage");
		doc.appendChild(root);
		
		addElement(doc, root, "serverId", 	 String.valueOf(msg.getServerId()));
		addElement(doc, root, "requestId",   msg.getRequestId());
		addElement(doc, root, "clientIp",	 msg.getClientIp());
		addElement(doc, root, "clientPort",  String.valueOf(msg.getClientPort()));
		addElement(doc, root, "timestamp",	 String.valueOf(msg.getTimestamp()));
		addElement(doc, root, "controlType", msg.getControlType().name());
		
		Element parameters = doc.createElement("parameters");
		root.appendChild(parameters);
		
		for (Map.Entry<String, String> entry : msg.getParameters().entrySet()) {
			Element parameter = doc.createElement("parameter");
			addElement(doc, parameter, "key", 	entry.getKey());
			addElement(doc, parameter, "value", entry.getValue());
			parameters.appendChild(parameter);
		}
	}
	
	private void serializeResponse(Document doc, ControlResponse msg) {
		Element root = doc.createElement("controlResponse");
		doc.appendChild(root);
		
		addElement(doc, root, "serverId",    String.valueOf(msg.getServerId()));
		addElement(doc, root, "timestamp",   String.valueOf(msg.getTimestamp()));
		addElement(doc, root, "success",     String.valueOf(msg.isSuccess()));
		addElement(doc, root, "description", msg.getDescription());
	}
	
	@Override
	public Message deserialize(String data, Class<? extends Message> type) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new InputSource(new StringReader(data)));
			doc.getDocumentElement().normalize();
			
			if (type == DistributionMessage.class) {
				return deserializeDistribution(doc);
			} else if (type == ControlMessage.class) {
				return deserializeControl(doc);
			} else if (type == ControlResponse.class) {
				return deserializeResponse(doc);
			}
			
			throw new IllegalArgumentException("Message type unknown: " + type);
			
		} catch (Exception e) {
			throw new RuntimeException("Error deserializing XML: " + e.getMessage());
		}
	}
	
	private DistributionMessage deserializeDistribution(Document doc) {
		int 		serverId 	= Integer.parseInt(getText(doc, "serverId"));
		String 		serverIp 	= getText(doc, "serverIp");
		int 		controlPort = Integer.parseInt(getText(doc, "controlPort"));
		long 		timestamp 	= Long.parseLong(getText(doc, "timestamp"));
		
		DistributionMessage msg = new DistributionMessage(serverId, EncodingType.XML, serverIp, controlPort);
		msg.setTimestamp(timestamp);
		
		NodeList variables = doc.getElementsByTagName("variable");
		for (int i = 0; i < variables.getLength(); i++) {
			Element v = (Element) variables.item(i);
			String name = v.getElementsByTagName("name").item(0).getTextContent();
			double value = Double.parseDouble(v.getElementsByTagName("value").item(0).getTextContent());
			String unit = v.getElementsByTagName("unit").item(0).getTextContent();
			msg.addVariable(new SensorVariable(name, value, unit));
		}
		
		return msg;
	}
	
	private ControlMessage deserializeControl(Document doc) {
		int 		serverId 	= Integer.parseInt(getText(doc, "serverId"));
		String 		clientIp 	= getText(doc, "clientIp");
		int 		clientPort 	= Integer.parseInt(getText(doc, "clientPort"));
		long 		timestamp 	= Long.parseLong(getText(doc, "timestamp"));
		ControlType controlType = ControlType.valueOf(getText(doc, "controlType"));
		
		ControlMessage msg = new ControlMessage(serverId, EncodingType.XML, controlType, clientIp, clientPort);
		msg.setTimestamp(timestamp);
		
		msg.setRequestId(getText(doc, "requestId"));
		
		NodeList parameters = doc.getElementsByTagName("parameter");
		for (int i = 0; i < parameters.getLength(); i++) {
			Element p = (Element) parameters.item(i);
			String key = p.getElementsByTagName("key").item(0).getTextContent();
			String value = p.getElementsByTagName("value").item(0).getTextContent();
			msg.addParameter(key, value);
		}
		
		return msg;
	}
	
	private ControlResponse deserializeResponse(Document doc) {
		int serverId = Integer.parseInt(getText(doc, "serverId"));
		long timestamp = Long.parseLong(getText(doc, "timestamp"));
		boolean success = Boolean.parseBoolean(getText(doc, "success"));
		String description = getText(doc, "description");
		
		ControlResponse msg = new ControlResponse(serverId, EncodingType.XML, success, description);
		msg.setTimestamp(timestamp);
		return msg;
	}
	
	private void addElement(Document doc, Element parent, String name, String value) {
		Element e = doc.createElement(name);
		e.setTextContent(value);
		parent.appendChild(e);
	}
	
	private String getText(Document doc, String tag) {
		return doc.getElementsByTagName(tag).item(0).getTextContent();
	}
	
	private String docToString(Document doc) throws Exception {
		Transformer transformer = TransformerFactory.newInstance().newTransformer();
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(doc), new StreamResult(writer));
		return writer.toString();
	}
}
