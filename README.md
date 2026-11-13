# Sistema distribuido de calidad del aire

Práctica 2 de **Programación para las Comunicaciones**. Sistema cliente-servidor sobre UDP en Java:
varios servidores emiten datos de sensores de calidad del aire por **broadcast**, y los clientes los
reciben y pueden enviar órdenes de control a un servidor concreto por **unicast**. Los mensajes se
serializan en **XML** o **JSON**, y la codificación puede cambiarse en tiempo de ejecución.

## Qué hace

- **3 servidores** heterogéneos que emiten tramas periódicas por broadcast (1 Hz por defecto), con
  valores aleatorios nuevos en cada trama dentro de un rango razonable para cada variable.
- **Clientes** que reciben las tramas de todos los servidores y las muestran por consola. Pueden
  ejecutarse **varios clientes a la vez** en el mismo equipo.
- **Mensajes de control** de un cliente a un servidor concreto, que solo afectan a ese servidor.
- **Serialización XML o JSON** elegida por cada servidor. El cliente procesa en un mismo flujo
  tramas con distinta codificación.
- **Validación explícita del XML** recibido contra esquemas XSD, en los tres tipos de mensaje.
- **Análisis XML con DOM o SAX**, conmutable en tiempo de ejecución desde el cliente.
- **Reenvío de controles** ante pérdidas, sin aplicar dos veces el mismo control.
- **Almacenamiento en fichero** de todo lo recibido, en el extremo receptor.

### Variables por servidor

| Servidor | Variable | Unidad inicial | Rango |
|---|---|---|---|
| 1 | temperatura | degC | 20 – 35 |
| 1 | humedad | % | 40 – 80 |
| 1 | presion | hPa | 1000 – 1020 |
| 2 | NO2 | ug/m3 | 10 – 60 |
| 2 | SO2 | ug/m3 | 5 – 35 |
| 2 | PM10 | ug/m3 | 15 – 55 |
| 3 | O3 | ug/m3 | 60 – 100 |
| 3 | CO | mg/m3 | 0.1 – 0.6 |
| 3 | viento | km/h | 0 – 20 |

Las unidades se escriben en ASCII para que se vean correctamente en cualquier consola.

### Mensajes de control

| Tipo | Parámetros | Efecto |
|---|---|---|
| `CHANGE_ENCODING` | `encoding` = `XML` o `JSON` | Cambia la codificación del servidor |
| `CHANGE_FREQ` | `freq` = entero entre 1 y 10 | Cambia la frecuencia de emisión (Hz) |
| `TOGGLE_ACTIVE` | — | Activa o desactiva el envío de tramas |
| `CHANGE_UNITS` | `variable`, `unit` | Cambia la unidad de una variable, convirtiendo también su valor |

El servidor valida los parámetros y responde `[OK]` o `[FAIL]` con una descripción. Un control
inválido no altera el estado del servidor.

**Unidades admitidas por `CHANGE_UNITS`.** Solo se convierte dentro de la misma magnitud:

| Magnitud | Unidades |
|---|---|
| Temperatura | `degC`, `degF`, `K` |
| Presión | `hPa`, `kPa`, `mmHg` |
| Concentración | `ug/m3`, `mg/m3` |
| Velocidad | `km/h`, `m/s`, `kn` |
| Proporción | `%` (sin alternativa) |

### Protocolo

Cada datagrama UDP lleva una cabecera de texto, un salto de línea y el contenido en XML o JSON:

```
P2|TYPE=DIST|ENC=XML|SRV=1|SRVPORT=9877|TS=1794479721425
<contenido>
```

| Campo | Significado |
|---|---|
| `P2` | Identificador del protocolo |
| `TYPE` | `DIST` (trama), `CTRL` (control) o `RESP` (respuesta) |
| `ENC` | Codificación del contenido: `XML` o `JSON` |
| `SRV` | Identificador del servidor |
| `SRVPORT` | Puerto de control del servidor |
| `TS` | Marca de tiempo en milisegundos |

El receptor lee la cabecera para saber cómo decodificar cada mensaje, lo que permite recibir
mensajes de distinta codificación en el mismo canal.

| Puerto | Uso |
|---|---|
| 9876 | Broadcast de tramas (compartido por todos los clientes) |
| 9877, 9878, 9879 | Control de los servidores 1, 2 y 3 |
| Efímero | Respuestas de control (lo asigna el sistema a cada envío) |

### Fiabilidad de los controles

UDP no garantiza la entrega, así que el cliente reenvía cada control hasta **3 veces**, con
**2 segundos** de espera por intento. Cada control lleva un identificador único (`requestId`,
un UUID) que se mantiene en los reenvíos. El servidor recuerda las respuestas de los últimos
100 controles: si recibe uno repetido, reenvía la respuesta guardada **sin volver a aplicarlo**.
Esto es imprescindible para `TOGGLE_ACTIVE`, que aplicado dos veces dejaría el servidor como estaba.

Si fallan los tres intentos, el cliente informa de un timeout. Eso significa que el resultado es
**desconocido**: el control pudo aplicarse y perderse solo las respuestas.

### Ficheros guardados

Todo lo recibido se guarda en `data/`, en UTF-8:

| Fichero | Contenido |
|---|---|
| `client<PID>_srv<N>_<ms>.xml/.json` | Trama del servidor N recibida por un cliente |
| `client<PID>_resp_srv<N>_<ms>.xml/.json` | Respuesta de control recibida por un cliente |
| `server<N>_ctrl_<ms>.xml/.json` | Control recibido por el servidor N |

El PID del proceso distingue los ficheros de clientes simultáneos.

## Estructura

```
src/main/java/pc/
  common/
    model/               Message, DistributionMessage, ControlMessage, ControlResponse, SensorVariable
    model/enums/         MessageType, EncodingType, ControlType
    protocol/            ProtocolHeader, PacketBuilder, PacketParser
    serialization/       MessageSerializer, SerializerFactory
    serialization/xml/   XMLSerializer, XMLParser, DOMXMLParser, SAXXMLParser,
                         SAXMessageHandler, XMLParserType, XMLParserConfig
    serialization/json/  JSONSerializer
    validation/          XMLValidator
    storage/             MessageStore
  server/                Server, ServerState, BroadcastSender, ControlReceiver, SensorSource, Unit
  client/                Client, BroadcastReceiver, ControlSender
src/main/resources/
  schemas/               distribution.xsd, control.xsd, response.xsd
```

## Requisitos

- JDK 8 o superior
- Maven 3.x (descarga automáticamente GSON 2.10.1 y Xerces 2.12.2)

## Compilar y ejecutar

Todo se ejecuta **desde la raíz del proyecto**, que es donde se crea la carpeta `data/`.

```
mvn package
```

Genera `target/practica2-1.0.0-jar-with-dependencies.jar`, que incluye todas las dependencias.

Lanzar los tres servidores, cada uno en su terminal:

```
java -cp target/practica2-1.0.0-jar-with-dependencies.jar pc.server.Server 1
java -cp target/practica2-1.0.0-jar-with-dependencies.jar pc.server.Server 2
java -cp target/practica2-1.0.0-jar-with-dependencies.jar pc.server.Server 3
```

Y uno o varios clientes, en otras terminales:

```
java -cp target/practica2-1.0.0-jar-with-dependencies.jar pc.client.Client
```

### Uso del cliente

El cliente muestra las tramas continuamente. Para enviar un control, pulsa **Enter**: se abre el
menú y las tramas que llegan mientras está abierto se acumulan y se muestran al cerrarlo
(hasta 50; las anteriores siguen guardadas en `data/`).

| Opción | Acción |
|---|---|
| 1 | Cambiar la codificación de un servidor |
| 2 | Cambiar la frecuencia de un servidor |
| 3 | Activar o desactivar un servidor |
| 4 | Cambiar la unidad de una variable de un servidor |
| 5 | Cambiar el parser XML del cliente (DOM o SAX) |
| 0 | Salir |

Cada trama indica su codificación y, si es XML, el parser con que se leyó: `[XML/DOM]`,
`[XML/SAX]` o `[JSON]`.

### Opciones de arranque

Se pasan con `-D` **antes** de `-cp`. En PowerShell hay que ponerlas entre comillas; en el resto
de terminales funcionan igual con o sin ellas.

| Opción | Valores | Efecto |
|---|---|---|
| `pc.xmlParser` | `DOM` (defecto) o `SAX` | Parser XML con que arranca el proceso |
| `pc.dropRate` | `0` (defecto) a `1` | Solo servidor: probabilidad de descartar cada control y cada respuesta, para simular pérdidas |

Por ejemplo, un servidor que lee con SAX y pierde un 30 % de los mensajes de control:

```
java "-Dpc.xmlParser=SAX" "-Dpc.dropRate=0.3" -cp target/practica2-1.0.0-jar-with-dependencies.jar pc.server.Server 1
```

## Limitaciones conocidas

- Los servidores y los clientes deben ejecutarse **en el mismo equipo**: el cliente envía los
  controles a `127.0.0.1`.
- **Varios clientes simultáneos** se ha comprobado en Windows. Se basa en `SO_REUSEADDR`, cuyo
  comportamiento con UDP depende del sistema operativo; en macOS podría no admitir un segundo
  cliente.