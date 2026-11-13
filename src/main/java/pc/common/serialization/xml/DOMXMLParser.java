package pc.common.serialization.xml;

import java.io.StringReader;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.xml.sax.InputSource;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.DistributionMessage;
import pc.common.model.Message;
import pc.common.model.SensorVariable;
import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;

public class DOMXMLParser implements XMLParser {
	
	@Override
	public Message parse(String xml, Class<? extends Message> type) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		Document doc = builder.parse(new InputSource(new StringReader(xml)));
		doc.getDocumentElement().normalize();
		
		if (type == DistributionMessage.class) {
			return parseDistribution(doc);
			
		} else if  (type == ControlMessage.class) {
			return parseControl(doc);
		
		} else if (type == ControlResponse.class) {
			return parseResponse(doc);
		}
		
		throw new IllegalArgumentException("Message type unknown: " + type);
	}
	
	private DistributionMessage parseDistribution(Document doc) {
		int serverId = Integer.parseInt(getText(doc, "serverId"));
		String serverIp = getText(doc, "serverIp");
		int controlPort = Integer.parseInt(getText(doc, "controlPort"));
		long timestamp = Long.parseLong(getText(doc, "timestamp"));
		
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
	
	private ControlMessage parseControl(Document doc) {
		int serverId = Integer.parseInt(getText(doc, "serverId"));
		String clientIp = getText(doc, "clientIp");
		int clientPort = Integer.parseInt(getText(doc, "clientPort"));
		long timestamp = Long.parseLong(getText(doc, "timestamp"));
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
	
	private ControlResponse parseResponse(Document doc) {
		int serverId = Integer.parseInt(getText(doc, "serverId"));
		long timestamp = Long.parseLong(getText(doc, "timestamp"));
		boolean success = Boolean.parseBoolean(getText(doc, "success"));
		String description = getText(doc, "description");
		
		ControlResponse msg = new ControlResponse(serverId, EncodingType.XML, success, description);
		msg.setTimestamp(timestamp);
		
		return msg;
	}
	
	private String getText(Document doc, String tag) {
		return doc.getElementsByTagName(tag).item(0).getTextContent();
	}
}
