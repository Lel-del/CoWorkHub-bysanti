# Registro de verificación

| Comprobación | Resultado |
|---|---|
| Java 21 y Maven 3.9.16 | Disponibles |
| POM XML | Válido |
| Análisis sintáctico mediante JavacTask.parse | 53 archivos Java, cero errores sintácticos; no implica compilación de tipos |
| node --check app.js | Aprobado |
| Datos SQL | Conteos estáticos coinciden con la guía; no ejecutados |
| BookingRules con javac/java | 11 comprobaciones aisladas aprobadas y transiciones válidas |
| Colección Postman | 14 escenarios definidos; pendientes de ejecución |
| OpenAPI | Borrador de 45 operaciones; exportación pendiente |
| mvn test | Bloqueado antes de compilar por DNS de repo.maven.apache.org |
| MySQL, API, frontend integrado, JWT, concurrencia | Pendientes de validación real |

## Pendientes para cierre

1. Resolver dependencias de Maven con acceso autorizado a Maven Central.
2. Compilar, corregir incompatibilidades de dependencias y arrancar con la base de pruebas.
3. Ejecutar y corregir import.sql si el esquema generado difiere.
4. Ejecutar pruebas Maven y los 14 escenarios Postman; guardar resultados.
5. Probar cada rol mediante el frontend y revisar Swagger; exportar el JSON real.
6. Confirmar la interpretación de devolución de horas en cancelaciones tardías.
7. Publicar el repositorio GitHub cuando el usuario indique el destino.

No se declara ningún escenario HTTP aprobado todavía.

## Revisión adicional

- Ejecutor independiente de los 14 escenarios: scripts/acceptance.mjs; sintaxis validada con Node.
- Intento de ejecución HTTP: falló en la conexión inicial (servicio no iniciado), 0 escenarios ejecutados. No se considera un resultado de aceptación.
- El arranque limpio de la prueba de contexto ahora requiere RUN_MYSQL_TESTS=true y usa una base coworkhub_test separada.
- La creación de reservas usa READ_COMMITTED junto con bloqueos pesimistas. Debe confirmarse con la prueba concurrente sobre MySQL.
