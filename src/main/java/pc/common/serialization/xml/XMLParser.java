package pc.common.serialization.xml;

import pc.common.model.Message;

public interface XMLParser {
	Message parse(String xml, Class<? extends Message> type) throws Exception;
}
