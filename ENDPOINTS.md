# Guía de Uso de la API - Sistema de Parqueadero

Esta guía contiene los comandos `curl` necesarios para probar todas las funcionalidades del sistema desde tu terminal (PowerShell, CMD o Bash).

---

## 1. Listar todos los Cajones
Obtiene el estado de todos los cajones de parqueo (ID, número, tipo y si están ocupados).

**Comando:**
```bash
curl -X GET http://localhost:8080/api/cajones
```

---

## 2. Registrar Entrada de Vehículo (Crear Ticket)
Registra el ingreso de un vehículo. 
- **tipoVehiculo**: Debe ser exactamente `CARRO` o `MOTO`.
- **cajonId**: Debe ser el ID de un cajón que esté libre (`ocupado: false`) y que coincida con el tipo de vehículo.

**Comando:**
```bash
curl -X POST http://localhost:8080/api/tickets/entrada \
     -H "Content-Type: application/json" \
     -d '{
           "placa": "ABC123",
           "tipoVehiculo": "CARRO",
           "cajonId": 1
         }'
```

---

## 3. Registrar Salida de Vehículo (Cerrar Ticket)
Calcula el valor a pagar y libera el cajón de parqueo.
- **{placa}**: Reemplaza el final de la URL con la placa del vehículo que va a salir.

**Comando:**
```bash
curl -X POST http://localhost:8080/api/tickets/salida/ABC123
```

---

## 4. Ejemplos de Pruebas de Errores
El sistema ahora devuelve mensajes claros gracias al `GlobalExceptionHandler`. Puedes forzar estos errores para probar:

### A. Intentar entrar en un cajón ocupado:
*(Usa un ID de cajón que ya esté en uso)*
```bash
curl -X POST http://localhost:8080/api/tickets/entrada \
     -H "Content-Type: application/json" \
     -d '{"placa": "XYZ789", "tipoVehiculo": "CARRO", "cajonId": 1}'
```

### B. Intentar registrar salida de una placa que no existe o no tiene ticket activo:
```bash
curl -X POST http://localhost:8080/api/tickets/salida/NOEXISTE
```

---

## Notas Adicionales
- La aplicación corre por defecto en el puerto `8080`.
- Si usas **Windows PowerShell**, es posible que necesites ajustar las comillas del JSON.
