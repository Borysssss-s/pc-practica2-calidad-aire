# Práctica 2

## common/model
- [x] MessageType
- [x] EncodingType
- [x] ControlType
- [x] SensorVariable
- [x] Message
- [x] DistributionMessage
- [x] ControlMessage
- [x] ControlResponse

## common/protocol
- [x] ProtocolHeader
- [x] PacketBuilder
- [x] PacketParser

## common/validation
- [ ] XMLValidator
- [ ] distribution.xsd
- [ ] control.xsd

## common/serialization
- [] MessageSerializer
- [] XMLSerializer
- [] JSONSerializer
- [] SerializerFactory

## server
- [] ServerState
- [] BroadcastSender
- [] ControlReceiver
- [] Server

## client
- [] BroadcastReceiver
- [] ControlSender
- [] Client