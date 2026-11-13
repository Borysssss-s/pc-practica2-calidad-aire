package pc.client;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Logger;

import pc.common.model.ControlResponse;
import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;
import pc.common.serialization.xml.XMLParserConfig;
import pc.common.serialization.xml.XMLParserType;

public class Client {
	
	private static final int BASE_CONTROL_PORT = 9877;
	
	private static final Logger logger = Logger.getLogger(Client.class.getName());
	
	public static void main(String[] args) throws Exception {
		Locale.setDefault(Locale.ENGLISH);
		
		String clientId = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
		logger.info("Client id: " + clientId);
		
		String clientIp = InetAddress.getLocalHost().getHostAddress();
		
		BroadcastReceiver receiver = new BroadcastReceiver(clientId);
		receiver.setDaemon(true);
		receiver.start();
		
		ControlSender sender = new ControlSender(clientIp, EncodingType.XML, clientId);
		Scanner scanner = new Scanner(System.in);
		
		System.out.println("Receiving data. Press Enter to open the control menu.");
		
		while (true) {
			scanner.nextLine();
			receiver.pauseDisplay();
			
			boolean exit = false;
			try {
				printMenu();
				String input = scanner.nextLine().trim();
				
				if (input.equals("0")) {
					exit = true;
				} else {
					handleInput(input, sender, scanner);
				}
			} finally {
				if (!exit) {
					receiver.resumeDisplay();
				}
			}
			
			if (exit) {
				logger.info("Client shutting down.");
				break;
			}
			
		}
		scanner.close();
	}
	
	private static void printMenu() {
		System.out.println("\n=== CONTROL MENU ===");
        System.out.println("1. Change encoding (XML/JSON)");
        System.out.println("2. Change frequency");
        System.out.println("3. Toggle active");
        System.out.println("4. Change units");
        System.out.println("5. Change XML parser (current: " + XMLParserConfig.getType() + ")");
        System.out.println("0. Exit");
        System.out.println("Any other key. Cancel");
        System.out.print("Option: ");
	}
	
	private static void handleInput(String input, ControlSender sender, Scanner scanner) {
		if (input.equals("5")) {
			changeXmlParser(scanner);
			return;
		}
		
		if (!input.matches("[1-4]")) {
	        System.out.println("Cancelled.");
	        return;
	    }
		
		int serverId = readServerId(scanner);
		if (serverId == -1) {
			return;
		}
		
		int serverPort = BASE_CONTROL_PORT + serverId - 1;
		String serverIp = "127.0.0.1";
		
		Map<String, String> params = new HashMap<>();
		ControlType type;
		
		switch (input) {
			case "1":
				type = ControlType.CHANGE_ENCODING;
				System.out.print("Encoding (XML/JSON): ");
				params.put("encoding", scanner.nextLine().trim().toUpperCase());
				break;
			case "2":
				type = ControlType.CHANGE_FREQ;
				System.out.print("Frequency (Hz): ");
				params.put("freq", scanner.nextLine().trim());
				break;
			case "3":
				type = ControlType.TOGGLE_ACTIVE;
				break;
			default:
				type = ControlType.CHANGE_UNITS;
				System.out.print("Variable name: ");
				params.put("variable", scanner.nextLine().trim());
				System.out.print("New unit (degC, degF, K, hPa, kPa, mmHg, ug/m3, mg/m3, km/h, m/s, kn): ");
				params.put("unit", scanner.nextLine().trim());
				break;
		}
		
		ControlResponse response = sender.send(serverIp, serverPort, serverId, type, params);
		System.out.println("\nResponse: " + response);
	}
	
	private static int readServerId(Scanner scanner) {
		System.out.print("Server ID (1-3): ");
		
		try {
			int id = Integer.parseInt(scanner.nextLine().trim());
			if (id >= 1 && id <= 3) {
				return id;
			}
		} catch (NumberFormatException e) {
			// Se trata igual que un valor fuera de rango
		}
		System.out.println("Invalid server ID. Cancelled.");
		return -1;
	}
	
	private static void changeXmlParser(Scanner scanner) {
		System.out.print("XML parser (DOM/SAX): ");
		String value = scanner.nextLine().trim().toUpperCase();
		
		try {
			XMLParserConfig.setType(XMLParserType.valueOf(value));
			System.out.println("XML parser changed to " + value);
			
		} catch (IllegalArgumentException e) {
			System.out.println("Unknown parser: " + value + ". Cancelled.");
		}
	}
}
