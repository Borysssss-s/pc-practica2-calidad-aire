package pc.client;

import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Logger;

import pc.common.model.ControlResponse;
import pc.common.model.enums.ControlType;
import pc.common.model.enums.EncodingType;

public class Client {
	
	private static final int BASE_CONTROL_PORT = 9877;
	private static final int CLIENT_PORT = 9999;
	
	private static final Logger logger = Logger.getLogger(Client.class.getName());
	
	public static void main(String[] args) throws Exception {
		String clientIp = InetAddress.getLocalHost().getHostAddress();
		
		BroadcastReceiver receiver = new BroadcastReceiver();
		receiver.setDaemon(true);
		receiver.start();
		
		ControlSender sender = new ControlSender(clientIp, CLIENT_PORT, EncodingType.XML);
		Scanner scanner = new Scanner(System.in);
		
		while (true) {
			printMenu();
			String input = scanner.nextLine().trim();
			
			if (input.equals("0")) {
				logger.info("Client shutting down.");
				break;
			}
			
			handleInput(input, sender, scanner);
		}
		
		scanner.close();
	}
	
	private static void printMenu() {
		System.out.println("\n=== CONTROL MENU ===");
        System.out.println("1. Change encoding (XML/JSON)");
        System.out.println("2. Change frequency");
        System.out.println("3. Toggle active");
        System.out.println("4. Change units");
        System.out.println("0. Exit");
        System.out.print("Option: ");
	}
	
	private static void handleInput(String input, ControlSender sender, Scanner scanner) throws Exception {
		System.out.print("ServerID (1-3): ");
		int serverId = Integer.parseInt(scanner.nextLine().trim());
		int serverPort = BASE_CONTROL_PORT + serverId - 1;
		String serverIp = "127.0.0.1";
		
		Map<String, String> params = new HashMap<>();
		ControlType type = null;
		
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
			case "4":
				type = ControlType.CHANGE_UNITS;
				System.out.print("Variable name: ");
				params.put("variable", scanner.nextLine().trim());
				System.out.print("New unit: ");
				params.put("unit", scanner.nextLine().trim());
				break;
			default:
				System.out.println("Unknown option.");
				return;
		}
		
		ControlResponse response = sender.send(serverIp, serverPort, serverId, type, params);
		System.out.println("\nResponse: " + response);
	}
}
