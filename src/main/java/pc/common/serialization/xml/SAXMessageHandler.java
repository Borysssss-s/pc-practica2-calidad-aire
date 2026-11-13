package pc.common.serialization.xml;

import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class SAXMessageHandler extends DefaultHandler {
	
	private final Map<String, String> fields = new HashMap<>();
	private final List<Map<String, String>> items = new ArrayList<>();
	private final StringBuilder text = new StringBuilder();
	private Map<String, String> currentItem;
	
	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) {
		text.setLength(0);
		
		if (isItem(qName)) {
			currentItem = new HashMap<>();
		}
	}
	
	@Override
	public void characters(char[] ch, int start, int length) {
		text.append(ch, start, length);
	}
	
	@Override
	public void endElement(String uri, String localName, String qName) {
		if (isItem(qName)) {
			items.add(currentItem);
			currentItem = null;
			
		} else if (currentItem != null) {
			currentItem.put(qName, text.toString().trim());
			
		} else {
			fields.put(qName, text.toString().trim());
		}
		
		text.setLength(0);
	}
		
	public String getField(String name) {
		String value = fields.get(name);
		if (value == null) {
			throw new IllegalArgumentException("Missing element: " + name);
		}
		
		return value;
	}
	
	public List<Map<String, String>> getItems() {
		return Collections.unmodifiableList(items);
	}
	
	private boolean isItem(String qName) {
		return qName.equals("variable") || qName.equals("parameter");
	}
	
}
