# Sistema distribuido de calidad del aire

Práctica 2 de **Programación para las Comunicaciones**. Un sistema distribuido
cliente-servidor sobre UDP en Java. Múltiples servidores emiten datos de sensores
meteorológicos por broadcast y un cliente los recibe y puede enviar órdenes de
control a cada servidor por unicast.

## Qué hace

- **3 servidores** que emiten tramas periódicas (1 Hz por defecto) con variables
  meteorológicas por UDP broadcast. Cada servidor escucha también en su propio
  puerto para recibir mensajes de control.
- **1 cliente** que recibe todas las tramas y las muestra por consola. Puede enviar
  mensajes de control a un servidor concreto en cualquier momento.
- **Serialización dual**: los mensajes se codifican en XML (con validación XSD) o
  JSON (con GSON), y la codificación puede cambiarse en tiempo de ejecución.
- **Almacenamiento**: cada mensaje recibido se guarda en fichero para verificación posterior.

## Estructura

    src/main/java/pc/
      common/
        model/         Message, DistributionMessage, ControlMessage, ControlResponse, SensorVariable
        protocol/      ProtocolHeader, PacketBuilder, PacketParser
        serialization/ MessageSerializer, XMLSerializer, JSONSerializer, SerializerFactory
        validation/    XMLValidator
      server/          Server, BroadcastSender, ControlReceiver, ServerState
      client/          Client, BroadcastReceiver, ControlSender
    src/main/resources/
      schemas/         distribution.xsd, control.xsd

## Requisitos

- JDK 8 o superior
- Maven 3.x
- GSON 2.10.1 (gestionado por Maven)
- Xerces 2.12.2 (gestionado por Maven)

## Compilar y ejecutar

Compilar con Maven:

    mvn clean package

Ejecutar un servidor (1, 2 o 3):

    java -cp target/practica2-1.0.0.jar pc.server.Server 1

Ejecutar el cliente:

    java -cp target/practica2-1.0.0.jar pc.client.Client