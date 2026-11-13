package pc.common.serialization.xml;

import java.io.StringWriter;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.DistributionMessage;
import pc.common.model.Message;
import pc.common.model.SensorVariable;
import pc.common.serialization.MessageSerializer;

public class XMLSerializer implements MessageSerializer {
	
	private final XMLParser domParser = new DOMXMLParser();
	private final XMLParser saxParser = new SAXXMLParser();
	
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
		XMLParser parser = XMLParserConfig.getType() == XMLParserType.SAX ? saxParser : domParser;
		
		try {
			return parser.parse(data, type);
			
		} catch (Exception e) {
			throw new RuntimeException("Error deserializing XML: " + e.getMessage());
		}
	}
	
	private void addElement(Document doc, Element parent, String name, String value) {
		Element e = doc.createElement(name);
		e.setTextContent(value);
		parent.appendChild(e);
	}
	
	private String docToString(Document doc) throws Exception {
		Transformer transformer = TransformerFactory.newInstance().newTransformer();
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(doc), new StreamResult(writer));
		return writer.toString();
	}
}
