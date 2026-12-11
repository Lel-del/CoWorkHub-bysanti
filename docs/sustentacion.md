# Notas para la sustentación

## Fase 1 — Configuración base

- **Maven:** administra dependencias, compilación, pruebas y empaquetado del proyecto. El archivo pom.xml centraliza su configuración.
- **Spring Boot:** inicia la aplicación y configura automáticamente los componentes según las dependencias disponibles.
- **@SpringBootApplication:** combina configuración, autoconfiguración y escaneo de componentes del paquete base.
- **Java 21:** versión requerida por el enunciado; Maven emplea esta versión al compilar.
- **spring-boot-starter-webmvc:** base para crear una API HTTP con Spring MVC.
- **spring-boot-starter-test:** dependencias de pruebas; la prueba contextLoads comprueba que el contexto de Spring pueda inicializarse.
- **application.properties:** configuración externa; el puerto se fija a 8080 según la guía.

Pregunta de práctica: ¿por qué no se activa todavía JPA ni Spring Security? Porque primero se verifica el arranque mínimo; la persistencia y la autorización se incorporan con sus configuraciones y pruebas, en sus fases correspondientes.

## Verificación de la fase 1

- Java 21.0.12.1: disponible y ejecutado.
- Maven 3.9.16: disponible dentro de IntelliJ y ejecutado con Java 21.
- pom.xml: XML válido; Spring Boot 4.1.0 y Java 21 configurados.
- Prueba mvn test: bloqueada antes de la compilación. El entorno no resuelve repo.maven.apache.org y no dispone del POM padre de Spring Boot 4.1.0 en la caché.
- No se declara el arranque ni la prueba contextLoads como aprobados hasta ejecutar Maven con acceso a las dependencias.

Commit propuesto tras verificar el arranque: chore: initialize Spring Boot project

## Fase 2 — Modelo JPA y repositorios

- Nueve entidades con las tablas oficiales, cuatro enumeraciones, relaciones LAZY y restricciones de unicidad.
- Room es dueño de la relación de muchos a muchos con Equipment; crea room_equipment.
- Member es dueño de la relación con UserAccount (nullable y única). La cuenta puede pertenecer a un empleado sin miembro.
- Booking tiene cascade ALL y orphanRemoval sobre BookingItem; eliminar un detalle no elimina servicios del catálogo.
- Las colecciones no se devuelven directamente en la API; los DTO serán records.
- Los repositorios permiten consultas derivadas y bloqueos pesimistas. El bloqueo por sala y miembro debe ocurrir dentro de la transacción de reserva; la verificación de concurrencia requiere la base real.
- BookingRules contiene funciones Java puras para RN-01, RN-02, RN-03, RN-07, RN-08 y RN-09. Prueba aislada compilada con javac 21: 11 comprobaciones aprobadas más transiciones válidas. No es una prueba integral de los 14 escenarios.

Pregunta: ¿Por qué usar BigDecimal? Para evitar errores de redondeo binario en las operaciones monetarias.
Pregunta: ¿Qué es PESSIMISTIC_WRITE? Solicita un bloqueo de escritura de la fila dentro de una transacción; otra operación sobre ese recurso debe esperar hasta liberar el bloqueo.
Pregunta: ¿Por qué la detección de solapamiento usa dos comparaciones estrictas? Porque los límites iguales de dos intervalos contiguos no son solapamiento.

## Fase 3 — Datos de prueba (preparados, no ejecutados)

import.sql contiene 2 sedes, 6 salas (una inactiva), 4 equipamientos, 3 servicios, 3 planes, 5 miembros (uno suspendido), 4 cuentas y 15 reservas con estados variados, así como equipamiento de salas y 3 detalles de reserva. Se verificaron estáticamente las cantidades de INSERT y el final de cada sentencia.

migration.sql es una copia para satisfacer el nombre alternativo utilizado en la última sección del enunciado; no ejecutar ambos scripts juntos. Hibernate ejecutará import.sql al crear el esquema.

Las cuentas de demostración usan la contraseña password (solo desarrollo), con hash BCrypt documentado por Spring Security: https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html. No se ha verificado el login en ejecución.

IMPORTANTE: ddl-auto=create borra y recrea las tablas al iniciar. Usar únicamente una base coworkhub de pruebas dedicada; no se ejecutó contra MySQL en esta sesión.

Maven continúa bloqueado por DNS de Maven Central; no se ha compilado el proyecto completo ni iniciado la aplicación.

## Fases 4–9 — API, reservas, errores, seguridad, Swagger y frontend

- Los controladores reciben DTO record con @Valid y devuelven DTO, no entidades.
- CatalogService y MemberService separan las operaciones HTTP de la persistencia.
- BookingService serializa la creación con bloqueos de miembro y sala, consulta cruces y calcula horas/costo antes de guardar.
- Los importes de servicios guardan appliedUnitPrice y recalculan el total al agregar/eliminar.
- ApiExceptionHandler unifica error, codigo y timestamp; las reglas de negocio responden 409.
- Spring Security valida firma, emisor y vencimiento del JWT. El login comprueba BCrypt y emite un token de 60 minutos. Los permisos se definen mediante @PreAuthorize y ResourceAccess.
- Springdoc documenta los DTO y controladores con el esquema Bearer. El archivo OpenAPI local es aún borrador.
- El frontend usa fetch, sessionStorage y formularios dinámicos. Oculta acciones según rol; la autorización real siempre reside en el servidor.

Pregunta: ¿por qué no confiar en que el botón esté oculto? El cliente puede enviar peticiones manualmente; el backend debe verificar cada permiso.
Pregunta: ¿por qué usar @Transactional al crear un miembro? Cuenta y miembro deben guardarse juntos, o ambos revertirse si ocurre un error.
Pregunta: ¿qué diferencia hay entre 401 y 403? 401 indica falta de autenticación válida; 403 indica que el usuario autenticado carece de permiso.
Pregunta: ¿por qué guardar appliedUnitPrice? El precio de un servicio puede cambiar después de la reserva, pero el cálculo histórico debe conservarse.

Interpretación provisional de RN-08: las reservas CANCELLED no cuentan como consumo mensual; una cancelación tardía genera el cargo económico del 50%. La guía únicamente afirma devolución explícita con 24 horas o más; confirmar si las cancelaciones tardías deben retener horas.

La etapa intermedia Basic Auth no se ha ejecutado, y la final JWT no está validada en vivo debido al bloqueo de Maven.
