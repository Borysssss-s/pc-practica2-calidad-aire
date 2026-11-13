package pc.server;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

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
		
		if (serverId < 1 || serverId > 3) {
			System.err.println("Server id must be 1, 2 or 3");
			System.exit(1);
		}
		
		int controlPort = BASE_CONTROL_PORT + serverId - 1;
		String serverIp = InetAddress.getLocalHost().getHostAddress();
		
		ServerState state = new ServerState(serverId, controlPort, serverIp);
		
		logger.info("Starting server " + serverId + " on " + serverIp + ":" + controlPort);
		
		List<SensorSource> sources = createSources(serverId);
		
		BroadcastSender sender = new BroadcastSender(state, sources);
		
		ControlReceiver receiver = new ControlReceiver(state, sources);
		
		sender.setDaemon(false);
		receiver.setDaemon(false);
		
		sender.start();
		receiver.start();
		
		logger.info("Server " + serverId + " running. Press Ctrl+C to stop.");
	}
	
	private static List<SensorSource> createSources(int serverId) {
		List<SensorSource> sources = new ArrayList<>();

		switch (serverId) {
			case 1:
				sources.add(new SensorSource("temperatura", Unit.DEG_C, 20, 35));
				sources.add(new SensorSource("humedad", Unit.PERCENT, 40, 80));
				sources.add(new SensorSource("presion", Unit.HPA, 1000, 1020));
				break;
			case 2:
				sources.add(new SensorSource("NO2", Unit.UG_M3, 10, 60));
				sources.add(new SensorSource("SO2", Unit.UG_M3, 5, 35));
				sources.add(new SensorSource("PM10", Unit.UG_M3, 15, 55));
				break;
			case 3:
				sources.add(new SensorSource("O3", Unit.UG_M3, 60, 100));
				sources.add(new SensorSource("CO", Unit.MG_M3, 0.1, 0.6));
				sources.add(new SensorSource("viento", Unit.KM_H, 0, 20));
				break;
		}

		return sources;
	}
}
