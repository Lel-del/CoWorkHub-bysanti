# CoWorkHub — Matriz de trazabilidad de la rúbrica

| Criterio | Puntos | Evidencia prevista | Estado |
|---|---:|---|---|
| Análisis y diseño | 10 | docs/analisis-diseno.md: actores, casos de uso, glosario, DER, alcance, supuestos y esta matriz | Diseño documentado; evidencia en analisis-diseno.md |
| Modelo de datos JPA | 8 | Entidades, relaciones, restricciones, MySQL y pruebas de persistencia | Tablas recibidas; implementación pendiente |
| Reservas y disponibilidad | 7 | Servicio transaccional, validación de solapamiento y restricciones; prueba de concurrencia | Reglas recibidas; implementación pendiente |
| Costos y cancelaciones | 8 | Cálculo de horas incluidas, excedentes, descuentos, servicios y cargos; pruebas por caso | Reglas recibidas; implementación pendiente |
| Estados, integridad y permisos | 7 | Transiciones válidas, propiedad de recursos y pruebas de acceso | Reglas y endpoints recibidos |
| Arquitectura y calidad | 8 | Capas, inyección por constructor, transacciones y consultas eficientes | Pendiente implementación |
| Excepciones y HTTP | 6 | Manejo global, error/codigo/timestamp, pruebas de códigos HTTP | Códigos recibidos |
| Seguridad JWT y roles | 8 | Autenticación, BCrypt, JWT con expiración, autorización y pruebas | Permisos recibidos |
| Documentación y Swagger | 6 | Swagger UI, docs/openapi.json, README y ejemplos | Pendiente implementación |
| Pruebas, frontend y control de versiones | 8 | Colección de 14 escenarios, frontend, evidencias y commits por fase | Escenarios documentados en aceptacion.md |
| **Total** | **76** | | |

## Criterio de cierre por fase

1. Verificar que el código cubre el requisito oficial sin funcionalidades ajenas.
2. Ejecutar las pruebas pertinentes y registrar resultados reales.
3. Actualizar la matriz con archivos verificables y el estado del requisito.
4. Realizar un commit por fase terminada.
5. No declarar cumplido un criterio con evidencia faltante.

## Fuentes

- Guía CoWorkHub: Markdown pegado(2).md (texto y tablas 1–17 disponibles).
- Rúbrica: criterios y puntos aportados por Santiago.

