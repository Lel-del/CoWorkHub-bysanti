# Escenarios de aceptación oficiales
| # | Escenario | Resultado |
|---|---|---|
| 1 | Sala libre con dos servicios | 201, costo calculado |
| 2 | Solapamiento | 409 RN-01 |
| 3 | Reserva 10–11 contigua a 9–10 | 201 |
| 4 | 45 minutos o fuera del horario | 409 |
| 5 | Cancelación 30 horas antes | 200, cargo 0 |
| 6 | Cancelación 5 horas antes | 200, cargo 50% |
| 7 | Cancelación 1 hora antes | 409 |
| 8 | Confirmar cancelada | 409 |
| 9 | Miembro consulta reserva ajena | 403 |
| 10 | Sin token o token alterado | 401 |
| 11 | Eliminar sala con reservas futuras | 409 |
| 12 | Crear sede sin nombre | 400 |
| 13 | Dos solicitudes simultáneas misma sala y horario | Una 201 y otra 409 |
| 14 | Listar miembros SUSPENDED | 200, solo suspendidos |

Estado: **14/14 ejecutados y aprobados** el 2026-12-14 contra la API HTTP real (`scripts/acceptance.mjs` sobre MySQL 8.4). Ver `verificacion.md`.
