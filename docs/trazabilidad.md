# Matriz de trazabilidad

| Criterio | Puntos | Evidencias implementadas | Verificación |
|---|---:|---|---|
| Análisis y diseño | 10 | analisis-diseno.md, DER, casos, alcance, trazabilidad | Revisado |
| Modelo JPA | 8 | 9 entidades, 4 enums, 9 repositorios, import.sql | Sintaxis y conteos; JPA pendiente |
| Reservas y disponibilidad | 7 | BookingRules, BookingServiceImpl, AvailabilityController, locks | Reglas aisladas probadas; integración pendiente |
| Costos y cancelaciones | 8 | BookingRules, BookingServiceImpl, BookingItem | Cálculos aislados probados; API pendiente |
| Estados, integridad y permisos | 7 | BookingRules, servicios CRUD, ResourceAccess, restricciones DB | Transiciones aisladas; DB y permisos pendientes |
| Arquitectura y calidad | 8 | presentation, business, persistence, config, security; interfaces y transacciones | Revisión estática |
| Excepciones y HTTP | 6 | BusinessException, ApiExceptionHandler, SecurityConfig | Verificado HTTP 2026-12-14 (ver verificacion.md) |
| Seguridad JWT y roles | 8 | SecurityConfig, AuthService, BCrypt, @PreAuthorize | Verificado HTTP 2026-12-14: escenarios 9, 10 y sondas por rol |
| Swagger y documentación | 6 | OpenApiConfig, openapi.json borrador, README | Exportación pendiente |
| Pruebas, frontend y Git | 8 | BookingRulesTest, colección 14 casos, static/, Git | Sintaxis comprobada; aceptación pendiente |
| **Total** | **76** | **Cobertura de código, no puntuación ganada** | |

La tabla 17 de la guía establece también ponderaciones agrupadas; esta matriz usa la rúbrica de 76 puntos proporcionada por el usuario. Ninguna funcionalidad se declara validada sin ejecución real.
