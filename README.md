# CoWorkHub

Aplicación web académica individual para gestionar sedes de coworking, salas, miembros, planes y reservas.

## Tecnologías

Java 21, Spring Boot 4.1.0, Maven, MySQL 8, JPA/Hibernate, Spring Security, JWT, Springdoc OpenAPI, HTML, CSS y JavaScript puro.

## Requisitos previos

- JDK 21 y Maven 3.9.x.
- MySQL 8 instalado o Docker.
- Puerto 8080 libre.
- Conexión a Maven Central la primera vez para descargar las dependencias.

## Preparar MySQL

Opción A: ejecutar como administrador de MySQL únicamente en una instancia de desarrollo:

    CREATE DATABASE IF NOT EXISTS coworkhub CHARACTER SET utf8mb4;
    CREATE USER IF NOT EXISTS 'coworkhub'@'localhost' IDENTIFIED BY 'coworkhub';
    GRANT ALL PRIVILEGES ON coworkhub.* TO 'coworkhub'@'localhost';

Opción B: Docker (una sola línea en Windows):

    docker run -d --name coworkhub-mysql -e MYSQL_DATABASE=coworkhub -e MYSQL_USER=coworkhub -e MYSQL_PASSWORD=coworkhub -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -v coworkhub-datos:/var/lib/mysql mysql:8.4

Comprobar que la base esté disponible antes de iniciar.

## Configuración

| Variable | Valor por defecto |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/coworkhub |
| DB_USERNAME | coworkhub |
| DB_PASSWORD | coworkhub |
| DB_DDL_AUTO | create |
| JWT_SECRET | Si no se define, clave aleatoria efímera para desarrollo. Configurar una clave de al menos 32 bytes para conservar tokens entre reinicios. |

**Advertencia:** ddl-auto=create borra y recrea las tablas al iniciar. Emplear una base de pruebas dedicada. Hibernate ejecuta import.sql. migration.sql es una copia alternativa entregada por la discrepancia del enunciado; no ejecutar los dos scripts juntos.

## Ejecutar

Desde la carpeta del proyecto, utilizando un terminal con Java 21 (con Maven o con el wrapper incluido):

    mvn spring-boot:run

    # En Windows, sin Maven instalado (requiere JAVA_HOME apuntando a un JDK 21):
    .\mvnw.cmd spring-boot:run

- Frontend: http://localhost:8080/
- Swagger: http://localhost:8080/doc/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs
- Salud: http://localhost:8080/actuator/health

El frontend es estático y se sirve desde el mismo backend; no requiere Node ni servidor separado.

## Usuarios de prueba

| Usuario | Contraseña de demostración | Rol |
|---|---|---|
| admin | password | ADMIN |
| recepcion | password | RECEPTIONIST |
| ana | password | MEMBER |
| luis | password | MEMBER |

Solo usar estas credenciales con los datos de desarrollo. ADMIN escribe catálogos; ADMIN y RECEPTIONIST gestionan miembros y reservas; MEMBER consulta catálogos y disponibilidad y opera sus propias reservas.

## Pruebas

    mvn test

Importar docs/CoWorkHub.postman_collection.json y ejecutar los 14 escenarios en orden sobre una base de pruebas. El primer escenario prepara recursos únicos; el caso 13 lanza dos solicitudes simultáneas.

Una vez arrancado el servicio, exportar la especificación real:

    curl.exe http://localhost:8080/v3/api-docs -o docs/openapi.json

`docs/openapi.json` es la exportación real del servicio en ejecución (27 rutas, 46 operaciones), incluidos los grupos 01-autenticacion, 02-catalogos, 03-miembros y 04-reservas.

## Documentación

- docs/analisis-diseno.md: casos de uso, DER, reglas y decisiones.
- docs/trazabilidad.md: rúbrica.
- docs/aceptacion.md: lista de escenarios.
- docs/sustentacion.md: conceptos para estudiar.
- docs/verificacion.md: resultados comprobados y pendientes.

## Estado de verificación

Verificado el 2026-12-14 contra MySQL 8.4 real: `mvnw test` en verde (6 pruebas, incluida la de contexto con base `coworkhub_test`), los 14 escenarios de aceptación de `scripts/acceptance.mjs` contra la API HTTP real, y sondas adicionales de endpoints no cubiertos por los 14 casos (perfil, disponibilidad, consumo, RN-04/05/06/07/10/11 y permisos por rol). El frontend se sirve desde el mismo backend en `/` (HTTP 200).

### Ejecución automatizada alternativa a Postman

Con Node.js 22+ y la aplicación en ejecución, desde la raíz del repositorio:

    node scripts/acceptance.mjs

El script usa la API HTTP real, crea datos de prueba y verifica los 14 casos, incluido el envío concurrente. Termina con código de salida distinto de cero si falla algún escenario. Usar solo una base de desarrollo dedicada.

Por seguridad, la prueba que inicializa el contexto Spring está deshabilitada por defecto y usa exclusivamente la base coworkhub_test. Crear esa base y su usuario de pruebas, y después ejecutar en PowerShell:

    $env:RUN_MYSQL_TESTS='true'
    mvn test

La prueba de contexto usa TEST_DB_USERNAME y TEST_DB_PASSWORD si se definen. El esquema de pruebas se recrea y elimina durante la prueba. Las pruebas unitarias se ejecutan con mvn test sin activar la prueba de contexto.
