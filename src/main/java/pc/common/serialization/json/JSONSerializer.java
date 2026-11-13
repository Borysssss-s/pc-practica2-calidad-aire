package pc.common.serialization.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

import pc.common.model.ControlMessage;
import pc.common.model.ControlResponse;
import pc.common.model.DistributionMessage;
import pc.common.model.Message;
import pc.common.serialization.MessageSerializer;

public class JSONSerializer implements MessageSerializer {
	
	private final Gson gson;
	
	public JSONSerializer() {
		this.gson = new GsonBuilder()
						.registerTypeAdapter(Message.class, new MessageDeserializer())
						.setPrettyPrinting()
						.create();
								
	}
	
	@Override
	public String serialize(Message message) {
		return gson.toJson(message);
	}
	
	@Override
	public Message deserialize(String data, Class<? extends Message> type) {
		return gson.fromJson(data, type);
	}
	
	private static class MessageDeserializer implements JsonDeserializer<Message> {
		private final Gson gson = new Gson();
		
		@Override
		public Message deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
			
			String messageType = json.getAsJsonObject().get("type").getAsString();
			
			switch (messageType) {
				case "DIST": return gson.fromJson(json, DistributionMessage.class);
				case "CTRL": return gson.fromJson(json, ControlMessage.class);
				case "RESP": return gson.fromJson(json, ControlResponse.class);
				default: throw new JsonParseException("Message type unknown: " + messageType);
			}
		}
	}
}
