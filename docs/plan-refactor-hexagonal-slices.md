# Plan de refactor hexagonal de slices — tesoreria-guarani

Fecha: 2026-12-24 · Versión del servicio: `7.0.1`

Refactor completo de los slices de `tesoreria-guarani` con el mismo criterio aplicado en
`tesoreria-core`: capas hexagonales estrictas, eliminación del cross-slice, retiro de
utilidades legacy (`Jsonifier`/`Jsonifyable`) y guardrail arquitectural con allowlists
shrink-only.

## Estado de ejecución

- **Fase 0 — guardrail y baseline**: `CrossSliceArchitectureGuardTest` en
  `src/test/java/um/tesoreria/guarani/architecture/` valida capas, pureza de domain,
  application sin infraestructura/otros slices, infrastructure sólo por `domain.ports.in`
  de otro slice, controllers sin entidades JPA, ausencia de `@Query` y `@EntityGraph`.
  Las allowlists en `src/test/resources/architecture/` arrancaron con 67 archivos
  cross-slice, 4 `@EntityGraph` y 0 controllers/`@Query`.
- **Fase 1 — cadenas de catálogo y personas**: `academicas/ubicacion` y
  `academicas/responsableAcademica`; `requisitos/requisito` y
  `requisitos/requisitoPresentado`; `alumnos/tipoDocumento`, `personaDocumento`,
  `personaContacto` y `persona`; `alumnos/alumno`. Se retiraron asociaciones JPA
  cruzadas, `@EntityGraph`, el util `Jsonifier`/`Jsonifyable` y el uso de servicios/DTOs
  de otros slices en application. Cada consumidor usa puertos públicos `ports.in` y
  read models propios.
- **Fase 2 — propuestas y cursadas**: `propuestas/propuesta`,
  `propuestaTipo`, `propuestaResponsableAcademica`, `propuestaAspira`, `propuestaOferta`
  y `plan`; `cursadas/cursada`. Se rompió el ciclo `propuesta` ↔
  `propuestaResponsableAcademica` con `ObjectProvider` en el adaptador que enriquece el
  `propuestaRel` del standalone, y se reemplazaron las consultas derivadas que navegaban
  asociaciones por filtros sobre IDs obtenidos de puertos públicos.
- **Fase 3 — consumidores de aplicación**:
  `matriculados` (adaptador sobre puertos `ports.in` de 9 slices), `arancel` (nuevos
  gateways `ArancelAlumnoGateway`/`ArancelCursadaGateway` y DTO mapper web propio) y
  `morosidad` (gateways `MorosidadAlumnoGateway`, `MorosidadMorosoGateway`,
  `MorosidadExtensionGateway`; excepción de conflicto local). Los slices de morosidad
  (`moroso`/`morosoExt`) exponen factories escalares en sus puertos de alta.
- **Fase 4 — limpieza y contratos**: se eliminaron `util/Jsonifier` y
  `util/Jsonifyable`; los `@EntityGraph` de persistencia fueron reemplazados por mapeo
  dentro de adaptadores `@Transactional(readOnly = true)` y asociaciones explícitas
  dentro del mismo slice; `spring.jpa.open-in-view: false`; se conservaron rutas,
  permisos, DTOs/JSON, DDL y transacciones.
- **Fase 5 — cierre**: allowlists `cross-slice`, `controller-entity`, `query-annotation`
  y `entity-graph` en **0 entradas**; `./mvnw test`: **139 tests, 0 fallos, 0 errores**
  (1 test de contexto deshabilitado por requerir PostgreSQL).
- **Verificación en contenedor (2026-12-24)**: `./mvnw -DskipTests package` y
  `docker compose up -d --build tesoreria-guarani-service`; contenedor healthy,
  `/actuator/health` y readiness 200, registrado passing en Consul. Smoke con
  `X-Internal-Token`: `GET /cursada/documento/48396723/anioAcademico/2027` (7 cursadas),
  `POST /arancel/input` (alumno 49945/plan 215) y documento inexistente (200 con
  advertencia); endpoint sin JWT devuelve 401.

## Reglas de estilo del repo (verificadas)

- Sin fuentes ni dependencias Kotlin.
- Sin `@Query`, sin SQL escrito a mano nuevo y sin `@RequestParam` nuevos.
- Sin `@EntityGraph`.
- Sin imports de `util/` desde slices.
