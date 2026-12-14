# Registro de verificación

Verificación realizada el 2026-12-14 con JDK 21 (Microsoft), Maven wrapper 3.9.11 y MySQL 8.4 real
(instancia temporal desechable en el puerto 3307 de este equipo, porque el MySQL84 del sistema no
tenía creado el usuario `coworkhub`; el servicio del sistema no fue modificado).

| Comprobación | Resultado |
|---|---|
| `mvnw compile` | BUILD SUCCESS (51 archivos Java, release 21) |
| `mvnw test` (unitarias) | 6 pruebas, 0 fallos, 0 errores, 1 omitida (contexto MySQL sin activar) |
| `mvnw test` con `RUN_MYSQL_TESTS=true` contra `coworkhub_test` | 6 pruebas, 0 omitidas: el contexto Spring completo arranca con MySQL real |
| Arranque `spring-boot:run` + `import.sql` | OK: esquema creado y datos semilla cargados |
| `/actuator/health` | 200 `{"status":"UP", ...}` |
| Frontend en `/` | 200 (HTML y `app.js` servidos por el backend) |
| Swagger UI `/doc/swagger-ui.html` | 302 a la UI; `/v3/api-docs` 200 con 27 rutas y 46 operaciones |
| Escenarios oficiales 1-14 (`scripts/acceptance.mjs`, HTTP real) | **14/14 PASS** |
| Sondas extra (perfil RF-14, disponibilidad RF-03, consumo RF-10, RN-04/05/06/07/10/11, permisos MEMBER/RECEPTIONIST, 404, suspender/reactivar) | 27/27 PASS |

## Decisiones tomadas en esta verificación

- **RN-08 y consumo (RF-10):** la cancelación con 24 h o más devuelve las horas (cargo 0). La
  cancelación tardía (50 %) conserva el consumo de horas, tal como indica el texto de RN-08
  ("se devuelven las horas" solo en el primer caso). Implementado en
  `BookingServiceImpl.consumption`: una reserva `CANCELLED` solo se excluye del consumo si su
  `cancellationFee` es 0.
- **Grupos Swagger (módulo 06):** se agregaron los grupos `01-autenticacion`, `02-catalogos`,
  `03-miembros` y `04-reservas`. El endpoint general `/v3/api-docs` sigue exponiendo las 27 rutas.
- **`docs/openapi.json`:** exportación real desde `/v3/api-docs` con el servicio en ejecución
  (ya no es un borrador).

## Pendiente (fuera del alcance del código)

1. Publicar el repositorio en GitHub cuando el usuario indique el destino (este repositorio local
   aún no tiene remoto configurado).
