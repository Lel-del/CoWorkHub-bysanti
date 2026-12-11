# CoWorkHub — Análisis y diseño

Fuentes: enunciado y tablas 1–17 aportadas por Santiago. Rúbrica de 76 puntos.

## Alcance
Aplicación web monolítica para administrar sedes, salas, equipamiento, planes, servicios adicionales, miembros y reservas. Incluye disponibilidad, consumo mensual, costos, cancelaciones, estados, autenticación JWT, autorización por rol/propiedad, Swagger y 14 escenarios de aceptación. No incluye pasarelas de pago, correo, aplicaciones móviles ni microservicios.

## Actores
| Actor | Permisos |
|---|---|
| ADMIN | Todas las operaciones; único rol que modifica catálogos. |
| RECEPTIONIST | Gestiona miembros y todas las reservas; consulta catálogos y disponibilidad. |
| MEMBER | Consulta catálogos/disponibilidad; crea, consulta, modifica servicios y cancela sus propias reservas; consulta solo su consumo. |
| No autenticado | Login, health, Swagger y recursos estáticos de la interfaz. |

## Glosario
- Sede: ubicación física con horario de apertura/cierre.
- Sala: recurso reservable de una sede, con tipo, capacidad, tarifa y equipamiento.
- Miembro: cliente asociado a un plan y opcionalmente a una cuenta.
- Cuenta: credencial BCrypt de empleado o miembro, con rol.
- Plan: horas incluidas, descuento de excedentes y límite de reservas activas futuras.
- Reserva: intervalo para una sala y un miembro, con asistentes, estado y costos.
- Servicio adicional: recurso cobrable por unidad. BookingItem conserva el precio aplicado.
- Consumo: horas incluidas, usadas, restantes y excedentes de un mes.
- Solapamiento: dos intervalos con intersección positiva; extremos contiguos no se cruzan.

## Modelo entidad-relación
```mermaid
erDiagram
    LOCATION ||--o{ ROOM : contiene
    ROOM }o--o{ EQUIPMENT : posee
    MEMBERSHIP_PLAN ||--o{ MEMBER : asigna
    MEMBER o|--o| USER_ACCOUNT : vincula
    ROOM ||--o{ BOOKING : recibe
    MEMBER ||--o{ BOOKING : realiza
    BOOKING ||--o{ BOOKING_ITEM : contiene
    ADDITIONAL_SERVICE ||--o{ BOOKING_ITEM : referencia
```
| Entidad | Tabla | Atributos (además de id) |
|---|---|---|
| Location | locations | name, city, address, openingTime, closingTime |
| Room | rooms | name, type, capacity, hourlyRate, active, location, equipment |
| Equipment | equipment | name |
| MembershipPlan | membership_plans | name, includedHoursPerMonth, overageDiscount, maxActiveBookings |
| Member | members | documentNumber, fullName, email, status, plan, userAccount |
| UserAccount | user_accounts | username, password, role |
| Booking | bookings | startTime, endTime, attendees, status, roomCost, servicesCost, totalCost, cancellationFee, room, member, items |
| AdditionalService | additional_services | name, unitPrice |
| BookingItem | booking_items | quantity, appliedUnitPrice, booking, additionalService |

room_equipment es la tabla de unión. Booking es propietario del ciclo de vida de BookingItem. Member puede carecer de cuenta; las cuentas de empleados no pertenecen a miembros.

## Casos de uso y trazabilidad funcional
| RF | Caso de uso | Endpoint(s) | RN |
|---|---|---|---|
| RF-01 | CRUD de catálogos | GET/POST /api/{recurso}; GET/PUT/DELETE /api/{recurso}/{id} (sedes, salas, equipamientos, servicios-adicionales, planes) | RN-11,12,13 |
| RF-02 | Gestionar miembros | GET/POST /api/miembros; GET/PUT/DELETE /api/miembros/{id}; PATCH /api/miembros/{id}/suspender o activar | RN-11,12,13 |
| RF-03 | Buscar salas libres | GET /api/disponibilidad?sedeId=&fecha=&horaInicio=&horaFin=&capacidadMinima=&equipamientoIds= | RN-01,02,03,04 |
| RF-04 | Crear reserva | POST /api/reservas | RN-01 a RN-07,13 |
| RF-05 | Consultar reservas | GET /api/reservas/{id}; GET /api/reservas?miembroId= o salaId=&fecha= o estado= | RN-13 |
| RF-06 | Modificar servicios | POST /api/reservas/{id}/servicios; DELETE /api/reservas/{id}/servicios/{servicioId} | RN-07,10,13 |
| RF-07 | Confirmar | POST /api/reservas/{id}/confirmar | RN-09,13 |
| RF-08 | Cancelar | POST /api/reservas/{id}/cancelar | RN-08,09,13 |
| RF-09 | Completar | POST /api/reservas/{id}/completar | RN-09,13 |
| RF-10 | Consumo | GET /api/miembros/{id}/consumo?mes=yyyy-MM | RN-07,08,13 |
| RF-11 | Login JWT 60 minutos | POST /auth/login | RN-13 |
| RF-12 | Seguridad | Bearer en endpoints protegidos; propiedad de recursos | RN-13 |
| RF-13 | Swagger | GET /doc/swagger-ui.html y /v3/api-docs | |
| RF-14 | Perfil | GET /auth/perfil | RN-13 |
| RF-15 | Salud | GET /actuator/health | |

### Reglas oficiales
- RN-01: solo PENDING/CONFIRMED bloquean horario; existe solapamiento si inicio existente < fin solicitado y fin existente > inicio solicitado. Serializar solicitudes concurrentes.
- RN-02: duración 30 min a 8 horas, múltiplos de 30 min, mismo día.
- RN-03: dentro del horario de sede, futura y anticipación mínima de una hora.
- RN-04: sala activa, asistentes no superiores a capacidad.
- RN-05: miembro ACTIVE.
- RN-06: máximo de reservas activas futuras según plan.
- RN-07: horas mensuales incluidas gratuitas; excedentes por tarifa horaria con descuento porcentual. Servicios por cantidad y precio aplicado al agregarlos.
- RN-08: 24 h o más sin cargo y devolución de horas; 2 h a menos de 24 h, 50% del costo de sala; menos de 2 h o ya iniciada, prohibido.
- RN-09: PENDING -> CONFIRMED -> COMPLETED; PENDING/CONFIRMED -> CANCELLED.
- RN-10: solo PENDING permite alterar servicios.
- RN-11: documento, email, usuario, nombre de sala por sede y nombres de equipamiento, servicio y plan únicos.
- RN-12: no eliminar recursos referenciados.
- RN-13: permisos por rol y propiedad.

## Decisiones de diseño y supuestos
- Identificadores Long autogenerados; LocalTime para horarios de sede, LocalDateTime para reservas; BigDecimal para precios y descuentos; enum persistido como STRING.
- Descuento se almacena como porcentaje 0–100, se divide por 100 al calcular.
- Intervalos contiguos permitidos. Las operaciones críticas usarán bloqueo JPA pesimista de sala y miembro en orden fijo para evitar cruces y exceso de reservas.
- Los servicios guardan precios históricos. El costo de sala se calcula al crear la reserva, no al editar sus servicios.
- La guía no define el formato de los DTO ni los nombres de sus campos; se utilizarán campos de entrada claro y consistentes, con identificadores para relaciones.
- Pendiente de aclaración: si una cancelación con menos de 24 h y costo de sala cero conserva las horas; la guía solo indica devolución explícita con al menos 24 h. No inferir cumplimiento de ese caso límite sin documentar política.
- Se requiere import.sql; la última sección también menciona migration.sql. Se conservará import.sql como fuente de datos y se documentará la discrepancia.
- Las capturas contienen dos ponderaciones diferentes (76 puntos y porcentajes de tabla 17); se verificará la cobertura de ambas, priorizando la rúbrica de 76 puntos aportada por el usuario.

## Arquitectura
Paquetes presentation (controladores, DTO, manejo HTTP), business (interfaces/implementaciones de servicio y reglas), persistence (entidades/repositorios), config y security. Inyección por constructor, transacciones en escrituras, DTO record, validación @Valid, consultas derivadas y fetch controlado para evitar N+1.
