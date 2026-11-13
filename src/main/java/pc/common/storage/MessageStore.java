package pc.common.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

import pc.common.model.enums.EncodingType;

public class MessageStore {
	
	private static final Path DATA_DIR = Paths.get("logs");
	private static final Logger logger = Logger.getLogger(MessageStore.class.getName());
	
	private MessageStore() { }
	
	public static void save(String prefix, String payload, EncodingType encoding) {
		String ext = encoding == EncodingType.XML ? ".xml" : ".json";
		Path file = DATA_DIR.resolve(prefix + "_" + System.currentTimeMillis() + ext);
		
		try {
			Files.createDirectories(DATA_DIR);
			Files.write(file, payload.getBytes(StandardCharsets.UTF_8));
			
		} catch (IOException e) {
			logger.warning("Could not save message to " + file + ": " + e.getMessage());
		}
	}
}
