package pc.common.model.enums;

public enum MessageType {
	DIST,	// mensaje de distribución (servidor -> clientes)
	CTRL,	// mensaje de control (cliente -> servidor)
	RESP	// respuesta de control (servidor -> cliente)
}
