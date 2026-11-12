package pc.server;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

import pc.common.model.SensorVariable;

public class Server {
	
	private static final int BASE_CONTROL_PORT = 9877;
	private static final Logger logger = Logger.getLogger(Server.class.getName());
	
	public static void main(String[] args) throws Exception {
		Locale.setDefault(Locale.ENGLISH);
		
		if (args.length < 1) {
			System.err.println("Usage: Server <serverId>");
			System.exit(1);
		}
		
		int serverId = Integer.parseInt(args[0]);
		int controlPort = BASE_CONTROL_PORT + serverId - 1;
		String serverIp = InetAddress.getLocalHost().getHostAddress();
		
		ServerState state = new ServerState(serverId, controlPort, serverIp);
		
		logger.info("Starting server " + serverId + " on " + serverIp + ":" + controlPort);
		
		List<SensorVariable> variables = createVariables(serverId);
		
		BroadcastSender sender = new BroadcastSender(state, variables);
		ControlReceiver receiver = new ControlReceiver(state);
		
		sender.setDaemon(false);
		receiver.setDaemon(false);
		
		sender.start();
		receiver.start();
		
		logger.info("Server " + serverId + " running. Press Ctrl+C to stop.");
	}
	
	private static List<SensorVariable> createVariables(int serverId) {
		List<SensorVariable> variables = new ArrayList<>();
		
		switch (serverId) {
			case 1:
				variables.add(new SensorVariable("temperatura", 20.0 + Math.random() * 15, "degC"));
				variables.add(new SensorVariable("humedad", 40.0 + Math.random() * 40, "%"));
				variables.add(new SensorVariable("presion", 1000.0 + Math.random() * 20, "hPa"));
				break;
			case 2:
				variables.add(new SensorVariable("NO2", 10.0 + Math.random() * 50,  "ug/m3"));
				variables.add(new SensorVariable("SO2", 5.0 + Math.random() * 30,  "ug/m3"));
				variables.add(new SensorVariable("PM10", 15.0 + Math.random() * 40,  "ug/m3"));
				break;
			case 3:
				variables.add(new SensorVariable("O3", 60.0 + Math.random() * 40,  "ug/m3"));
	            variables.add(new SensorVariable("CO", 0.1 + Math.random() * 0.5, "mg/m3"));
	            variables.add(new SensorVariable("viento", 0.0 + Math.random() * 20,  "km/h"));
	            break;
			default:
				logger.warning("Unknown server id: " + serverId);
		}
		
		return variables;
	}
}
