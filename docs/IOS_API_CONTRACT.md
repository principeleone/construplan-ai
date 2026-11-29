# Contrato API REST v1 para App Móvil iOS (ConstruPlan2)

Este documento define las puertas de integración listas en el backend para construir el aplicativo iOS (Swift / SwiftUI con `AVFoundation` / `VisionKit` para escaneo QR y `CoreImage` para renderizado QR).

## 1. Base URL y Autenticación
- **Base URL local**: `http://<IP-LOCAL>:8080/api/v1` (en producción usar **HTTPS** obligatorio para ATS de iOS).
- **Esquema**: JWT HS256 (`Bearer Token`), stateless (`SessionCreationPolicy.STATELESS`).
- **Cabeceras requeridas en rutas protegidas**:
  ```http
  Authorization: Bearer <token>
  Content-Type: application/json
  ```
- **Recomendación iOS**: almacenar `token` en **Keychain**, nunca en `UserDefaults`.

---

## 2. Endpoints Disponibles

### 2.1 Diagnóstico
- `GET /api/v1/health` *(Público)*
  - Respuesta `200 OK`:
    ```json
    {
      "status": "UP",
      "service": "ConstruPlan2 Mobile API",
      "version": "v1",
      "timestamp": "2026-11-28T22:40:00Z"
    }
    ```

### 2.2 Autenticación
- `POST /api/v1/auth/login` *(Público)*
  - Body:
    ```json
    {
      "username": "portero1",
      "password": "tu_password"
    }
    ```
  - Respuesta `200 OK`:
    ```json
    {
      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "tokenType": "Bearer",
      "expiresInSeconds": 43200,
      "user": {
        "id": 12,
        "username": "portero1",
        "role": "PORTERO",
        "roleDescription": "Portero"
      }
    }
    ```
- `GET /api/v1/auth/me` *(Autenticado)* — Retorna el objeto `ApiUserDto` del usuario del token.

### 2.3 Portero — Escaneo QR y Asistencia (`ROLE_PORTERO` o `ROLE_ADMIN`)
- `POST /api/v1/portero/scan`
  - El QR leído del fotocheck tiene formato `CP2:<uuid>` (también se acepta `<uuid>` o búsqueda alternativa por `dni`).
  - Body:
    ```json
    {
      "qrCode": "CP2:550e8400-e29b-41d4-a716-446655440000",
      "dni": null,
      "mode": "AUTO",
      "source": "IOS_QR",
      "deviceId": "iphone-garita-01"
    }
    ```
    Valores de `mode`: `AUTO` (detecta entrada o salida), `ENTRADA`, `SALIDA`.
  - Respuesta `200 OK` (Ejemplo **ENTRADA sin tarea asignada**):
    ```json
    {
      "success": true,
      "action": "ENTRADA",
      "recordId": 105,
      "timestamp": "07:32:14",
      "date": "2026-11-28",
      "employee": {
        "id": 8,
        "fullName": "Juan Pérez García",
        "dni": "45678912",
        "category": "OPERARIO"
      },
      "hasAssignedTask": false,
      "projectName": "Sin proyecto asignado",
      "taskName": "Sin tarea asignada",
      "baseHours": null,
      "extraHours": null,
      "alertSentToFieldEngineer": true,
      "message": "Ingreso registrado correctamente a las 07:32:14.",
      "warningMessage": "No tienes una tarea asignada para hoy. Por favor, acércate a tu MONITOR a cargo para que se te asigne tu tarea. Se ha enviado un aviso al Ingeniero de Campo."
    }
    ```
  - En la app iOS: cuando `hasAssignedTask == false`, mostrar una alerta visual destacada (color ámbar/naranja) con `warningMessage` para que el trabajador se acerque a su **MONITOR a cargo** y reciba su tarea.

- `GET /api/v1/portero/attendance/today`
  - Retorna el resumen y lista de marcaciones del día (`TodayAttendanceSummaryDto`).

### 2.4 Ingeniero de Campo — Alertas (`ROLE_CAMPO` o `ROLE_ADMIN`)
- `GET /api/v1/campo/alerts/pending` — Lista alertas `PENDIENTE` generadas por portería.
- `POST /api/v1/campo/alerts/{id}/attend` — Marca una alerta como `ATENDIDA`.

### 2.5 Empleado — Mi QR (`ROLE_EMPLEADO`)
- `GET /api/v1/empleado/qr` — Retorna `qrPayload` (`CP2:<uuid>`) para que la app iOS del empleado genere el código QR en pantalla con `CIQRCodeGenerator`.

---

## 3. Formato de Errores (`ApiErrorResponse`)
```json
{
  "timestamp": "2026-11-28T22:45:00Z",
  "status": 409,
  "errorCode": "DEBOUNCE_ACTIVE",
  "message": "El ingreso acaba de ser registrado a las 07:32:14. Espere unos minutos antes de marcar salida.",
  "path": "/api/v1/portero/scan"
}
```
Códigos `errorCode` principales:
- `INVALID_QR` (`400`), `INVALID_MODE` (`400`), `NO_ENTRY_FOUND` (`400`)
- `UNAUTHORIZED` (`401`), `INVALID_CREDENTIALS` (`401`)
- `FORBIDDEN` (`403`), `EMPLOYEE_INACTIVE` (`403`), `ACCOUNT_DISABLED` (`403`)
- `EMPLOYEE_NOT_FOUND` (`404`)
- `DEBOUNCE_ACTIVE` (`409`), `ALREADY_COMPLETED` (`409`)

---

## 4. Modelos Swift (`Codable`) de Referencia
```swift
struct GateScanRequest: Encodable {
    let qrCode: String?
    let dni: String?
    let mode: String
    let source: String
    let deviceId: String?
}

struct GateEmployeeSummary: Decodable {
    let id: Int
    let fullName: String
    let dni: String
    let category: String
}

struct GateScanResponse: Decodable {
    let success: Bool
    let action: String
    let recordId: Int
    let timestamp: String
    let date: String
    let employee: GateEmployeeSummary
    let hasAssignedTask: Bool
    let projectName: String
    let taskName: String
    let baseHours: Double?
    let extraHours: Double?
    let alertSentToFieldEngineer: Bool
    let message: String
    let warningMessage: String?
}
```
