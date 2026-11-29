# Public Integration Contracts (`/api/v1/**` for iOS)

- **Auth**: `POST /api/v1/auth/login` (`username`, `password`) -> returns `token` (JWT HS256, `Bearer`), `expiresInSeconds`, and `user` (`id`, `username`, `role`, `roleDescription`). `GET /api/v1/auth/me` validates current token. `GET /api/v1/health` is public.
- **Portero (ROLE_PORTERO / ROLE_ADMIN)**:
  - `POST /api/v1/portero/scan` (`qrCode` or `dni`, `mode`: `AUTO|ENTRADA|SALIDA`, `source`, `deviceId`) -> delegates to `GateAccessService.processScan`; returns `GateScanResponse` with `action`, `hasAssignedTask`, `alertSentToFieldEngineer`, and `warningMessage`.
  - `GET /api/v1/portero/attendance/today` -> returns `TodayAttendanceSummaryDto` with live counts and daily attendance list.
- **Campo (ROLE_CAMPO / ROLE_ADMIN)**:
  - `GET /api/v1/campo/alerts/pending` -> lists `FieldAlertDto` items in `PENDIENTE` status.
  - `POST /api/v1/campo/alerts/{id}/attend` -> marks alert as `ATENDIDA`.
- **Empleado (ROLE_EMPLEADO)**:
  - `GET /api/v1/empleado/qr` -> returns `EmployeeQrDto` (`qrPayload`: `CP2:<uuid>`, employee metadata).
- **Errors**: Standardized `ApiErrorResponse` (`timestamp`, `status`, `errorCode`, `message`, `path`) via `ApiExceptionHandler`.
