package pc.common.serialization;

import pc.common.model.Message;

public interface MessageSerializer {
	
	String serialize(Message message);
	
	Message deserialize(String data, Class<? extends Message> type);
}
