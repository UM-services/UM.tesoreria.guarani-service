# Changelog

## [8.0.0] - 2027-01-02

### Security
- **BREAKING — validación de audiencia y autoridades del JWT** (`src/main/java/um/tesoreria/guarani/configuration/security/SecurityConfig.java`): el `JwtDecoder` ahora exige además una audiencia permitida (`app.security.audiences`, por defecto `tesoreria,tesoreria-guarani-service`) mediante `SecurityConfig.AudienceValidator`; los tokens sin audiencia válida se rechazan. Las autoridades se construyen desde el claim `roles` (`ROLE_*`) y desde el claim `authorities` (agregado tal cual, por ejemplo `guarani.cursadas.servicio`).
- **BREAKING — eliminado el token interno compartido**: se retiró `InternalTokenFilter`, la propiedad `app.security.internal-token`, la variable `APP_INTERNAL_TOKEN` y el header `X-Internal-Token`. El llamado interno core → Guaraní y las llamadas autenticadas deben usar un JWT Bearer válido; ya no se acepta el header de token interno compartido.
- **JWT de servicio para llamadas sin usuario** (`src/main/java/um/tesoreria/guarani/configuration/security/ServiceTokenClient.java`): obtiene y cachea JWT de corta duración vía `POST {core}/auth/service-token` con `APP_SERVICE_CLIENT_ID`/`APP_SERVICE_CLIENT_SECRET` y la audiencia mapeada al servicio destino (`tesoreria-core-service`, `tesoreria-sender-service`, `tesoreria-facturador-service`, `tesoreria-mercadopago-service`, `tesoreria-aura-service`, `tesoreria-umhub-service`, `tesoreria-report-service`, `tesoreria-compras-service`, `tesoreria-auditoria-service`, `tesoreria-guarani-service`); los destinos externos y los casos sin credenciales no reciben token.
- **Propagación de autorización en llamadas salientes**: `GuaraniFeignAuthorizationConfig` reenvía el `Authorization` del request entrante en los clientes Feign o adjunta el JWT de servicio del destino; `CoreCatalogsClient` reenvía el `Authorization` entrante o usa el JWT de servicio de `tesoreria-core-service` para `/guaraniUbicacion`.
- **Identificación de servicio en auditoría** (`AuditSender`): los lotes enviados a `/api/tesoreria/auditoria/evento/lote` incluyen el header `X-Audit-Service: tesoreria-guarani` además de `X-API-Key`.

### Changed
- **`bootstrap.yml`**: `APP_LOGGING` por defecto pasa de `debug` a `info`; los defaults de PostgreSQL (`APP_SERVER`, `APP_DATABASE`, `APP_USERNAME`, `APP_PASSWORD`) quedan vacíos y deben configurarse por entorno; Actuator expone `health,info`, habilita health probes y fija `show-details: never`; SpringDoc, Swagger UI y `/v3/api-docs` quedan deshabilitados por defecto y se habilitan con `APP_SWAGGER_ENABLED=true`.
- **Documentación**: `README.md` y los diagramas `docs/diagrams/architecture.mmd`, `container.mmd`, `project-structure.mmd` y `audit-event-flow.mmd` reflejan la validación de audiencia, el JWT de servicio en llamadas Feign/catálogos, la eliminación de `InternalTokenFilter` y el header `X-Audit-Service`.

## [7.1.0] - 2026-12-28

### Added
- **Morosidad de alumnos** (`src/main/java/um/tesoreria/guarani/hexagonal/guarani/morosidad`): `PUT /api/tesoreria/guarani/morosidad/{alumno}` con body `{moroso, nroTransaccion, deuda}` aplica o remueve la morosidad de tesorería (tipo de deuda 1). Si `moroso=true`, crea la cabecera `moroso` cuando falta (requiere `nroTransaccion`) y crea o actualiza la extensión de deuda; si `moroso=false`, elimina la extensión de tesorería y conserva la cabecera si queda una deuda preexistente (tipo de deuda 2). Valida que el alumno exista en core (`MorosidadAlumnoAdapter`).
- **CRUD de morosos y extensiones**: `GET/POST/PUT/DELETE /api/tesoreria/guarani/moroso` (más `GET /moroso/alumno/{alumno}` y `GET /moroso/transaccion/{nroTransaccion}`) y `GET/POST/PUT/DELETE /api/tesoreria/guarani/morosoExt` (más `GET /morosoExt/moroso/{idMorosoExt}`). Nuevos permisos `guarani.morosidad.consultar` (lecturas) y `guarani.morosidad.administrar` (escrituras), además de `guarani.cursadas.servicio` para llamadas internas.
- **Tests de morosidad**: `ApplyMorosidadAlumnoUseCaseImplTest`, `MorosidadAlumnoControllerTest`, `MorosoGuaraniServiceTest`/`MorosoGuaraniControllerTest`, `MorosoExtGuaraniServiceTest`/`MorosoExtGuaraniControllerTest`, tests de adaptadores/repositorios y `MorosidadPostgresDevIT` (opt-in con `GUARANI_DEV_IT=true`).
- **Guardrail de arquitectura** (`src/test/java/um/tesoreria/guarani/architecture/CrossSliceArchitectureGuardTest.java` + `src/test/resources/architecture/`): valida capas, pureza de domain, aplicación sin infraestructura/otros slices, infrastructure sólo por `domain.ports.in`, controllers sin entidades, ausencia de `@Query` y `@EntityGraph`; baselines shrink-only en 0 entradas.

### Changed
- **Refactor hexagonal de slices** (`src/main/java/um/tesoreria/guarani/hexagonal/guarani`): se eliminó todo el cross-slice (67 archivos con imports cruzados) y el uso de servicios/DTOs/mappers de otros slices. Cada slice conserva modelos y DTOs propios; los consumidores usan puertos `domain.ports.in` del slice dueño mediante gateways/adaptadores en `infrastructure`. Se retiraron las asociaciones JPA entre slices, los `@EntityGraph` (4 repositorios) y se activó `spring.jpa.open-in-view: false`. No cambian rutas REST, permisos, DDL, transacciones ni contratos JSON.
- **Eliminación de `Jsonifier`/`Jsonifyable`** (`src/main/java/um/tesoreria/guarani/util`): los logs usan parámetros SLF4J; no queda `util/` en el proyecto.
- **Nuevos puertos y read models**: búsqueda de documentos por número movida a `personaDocumento`, enriquecimiento de personas/propuestas/requisitos/ubicaciones vía puertos públicos, gateways de arancel y morosidad, y modelos locales con los mismos campos JSON que los originales.
- **Tests**: 139 tests en verde; nuevos tests de `FindPersonaDocumentosByNroDocumentoUseCaseImpl`, de morosidad y adaptación de los tests de slices a los nuevos modelos/puertos.
- **Docker runtime-only y CI**: `Dockerfile` deja de compilar dentro de la imagen y copia `target/um.tesoreria.guarani-service.jar` (agrega `curl` y usuario no root con `--no-cache`); `.dockerignore` excluye fuentes y deja sólo el JAR de `target/`. `maven.yml`, `deploy-develop.yml` y `deploy-staging.yml` suben/descargan el artefacto JAR entre los jobs de verificación e imagen y parallelizan tests con `-Dsurefire.forkCount=2`; `pom.xml` agrega `maven-surefire-plugin` con `forkCount=${surefire.forkCount}` (default 1) y `reuseForks=true`. `generate-docs.yml` actualiza `actions/upload-pages-artifact` a `v5`.
- **Documentación**: `README.md` y `docs/diagrams/*.mmd` describen los slices hexagonales aislados, los puertos `domain.ports.in` y los nuevos endpoints de morosidad; se agrega `docs/plan-refactor-hexagonal-slices.md`.
- **Verificación en contenedor (2026-12-24)**: imagen reconstruida, contenedor healthy, Consul passing y smoke OK de `/actuator/health`, `/cursada/documento/{doc}/anioAcademico/{anio}` y `POST /arancel/input`; endpoints sin JWT rechazan con 401.

## [7.0.1] - 2026-12-14

### Changed
- **Updated Spring Boot** from `4.1.2` to `4.2.0`, **Spring Cloud** from `2025.1.4` to `2026.0.0`, **SpringDoc OpenAPI** from `3.1.1` to `3.3.0` and **JaCoCo** from `0.8.15` to `0.8.16` (`pom.xml`). No endpoint, REST contract, permission key or configuration property changed.
- **Jackson 3 en `Jsonifier`** (`src/main/java/um/tesoreria/guarani/util/Jsonifier.java`): los imports pasan de `com.fasterxml.jackson.databind`/`com.fasterxml.jackson.core` a `tools.jackson.databind`/`tools.jackson.core`, la excepción capturada es `JacksonException` (la jerarquía de Jackson 3) y el `JsonMapper.Builder` deshabilita `DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES`, igual que el `ObjectMapper` de auditoría (`AuditDiffBuilder`/`AuditSender`). La salida JSON de los `log.debug`/`log.warn` de `GetAlumnosByNroDocumentoUseCaseImpl`, `CreatePersonalesByNroDocumentoUseCaseImpl` y `CreatePreuniversitarioByNroDocumentoUseCaseImpl` no cambia: sólo afecta a la serialización de logs.
- **Tests**: `AuditDiffBuilderTest` construye su `JsonMapper` con `FAIL_ON_NULL_FOR_PRIMITIVES` deshabilitado, la misma configuración que usa `Jsonifier`.
- **Updated documentation**: `README.md` version badge and description now reflect `7.0.1`, the technology badges and table list Spring Boot `4.2.0`, Spring Cloud `2026.0.0` and SpringDoc `3.3.0`, and the badge block adds Caffeine.

## [7.0.0] - 2026-12-12

### Added
- **Matriculados por facultad, sede y ciclo lectivo** (`src/main/java/um/tesoreria/guarani/hexagonal/guarani/matriculados`): `POST /api/tesoreria/guarani/matriculados/search` devuelve los alumnos con estado, carrera/plan y materias con su período (Anual / Semestre 1 / Semestre 2). `GET /api/tesoreria/guarani/matriculados/lectivos` devuelve los años disponibles. Filtros por `responsableAcademicaId`, `ubicacionId`, `anioAcademico`, `propuestaTipo`, `propuesta` e `incluirPasivos`; sin `@RequestParam` y sin `@Query`/SQL escrito a mano.
- **Insumo de arancel de grado** (`src/main/java/um/tesoreria/guarani/hexagonal/guarani/arancel`): `POST /api/tesoreria/guarani/arancel/input` devuelve el snapshot de sólo lectura que usa core para calcular el arancel: alumno, persona, plan, materias que cursa y todas las materias del plan con `anioPlan` y período (`ANUAL`, `PRIMER_SEMESTRE`, `SEGUNDO_SEMESTRE`, `OTRO`), más `advertencias` cuando falta el alumno, el plan o las materias, o hay períodos `OTRO`. No calcula ni escribe nada y sólo acepta la autoridad de servicio `guarani.cursadas.servicio`.
- **Seguridad del módulo Guaraní** (`src/main/java/um/tesoreria/guarani/configuration/security`): `SecurityConfig` habilita el resource server JWT RS256 validado contra el JWKS de core (`/api/tesoreria/core/auth/jwks`) y exige identidad en `/api/tesoreria/guarani/**`; `PermisoEvaluator` + `PermisosCacheService` resuelven y cachean 2 minutos los permisos de `GET /permisoEfectivo/usuario/{userId}` (fail-closed si core no responde); `GuaraniScopeService` acota matriculados por `responsableAcademicaId` y sede (`geograficaId`), salvo `guarani.alcance.global`; `CoreCatalogsClient` cachea el mapeo Guaraní ↔ Tesium de `/guaraniUbicacion`; `InternalTokenFilter` autentica el llamado core → Guaraní con `X-Internal-Token` y la autoridad `guarani.cursadas.servicio`.
- **Composición por puertos públicos**: nuevos métodos `getByPropuestaInAndUbicacion` (alumnos), `getByAnioAcademicoAndPropuestaIn` (aspirantes), `getByAlumnoInAndAnioAcademico`/`getAniosLectivos` (cursadas) y el slice `propuestas/plan` con `PlanGuaraniService`. El período de la materia sale de `sga_elementos_plan.periodo_de_cursada` → `sga_periodos_genericos`.
- **Tests**: `GetMatriculadosUseCaseImplTest`, `MatriculadosControllerTest`, `MatriculadoPostgresDevIT` (opt-in con `GUARANI_DEV_IT=true`), `ArancelInputServiceTest` y `ArancelInputControllerTest`. Verificado contra la base de desarrollo: FCE + Mendoza + 2027 + grado → 18 alumnos con 7 materias cada uno (4 de Semestre 1 + 3 de Semestre 2); persona 205530 → Lic. en Administración de Negocios, 7 materias.
- **Frontend**: opción **Matriculados** en el módulo Guaraní (`feature-guarani`) con filtros de facultad, sede, ciclo, tipo y carrera; tabla expandible con estado, carrera, plan y materias.

### Changed
- **Autorización por permiso en los endpoints existentes**: cada controller exige una clave `modulo.accion` (`guarani.catalogos.consultar`, `guarani.datos_personales.consultar`, `guarani.pendientes.consultar`, `guarani.pendientes.crear`, `guarani.beneficios.consultar`, `guarani.cursadas.consultar`); `cursada` y `arancel` aceptan además la autoridad de servicio `guarani.cursadas.servicio`. Las claves se administran en `tesoreria-core-service`.
- **Cursadas**: la respuesta agrega `alumno`, `comisionNombre`, `periodoLectivoNombre` y `fechaInscripcion`; el adaptador suma `findPlanMateriasByPlanVersion` (todas las materias del plan con año y período) y `findAniosLectivos` (años de `sga_periodos` con período genérico 1), y el mapper toma `fechaInscripcion` de `sga_insc_cursada`.
- **Auditoría**: el actor sale del `sub` numérico y del claim `login` del JWT; los headers `X-User-Id`/`X-Usuario-Id` y `X-Usuario-Login` quedan como respaldo.
- **Matriculados (UX 2026-12-12)**: al cambiar cualquier filtro (facultad, sede, ciclo, tipo, carrera o “incluir pasivos”) se limpia la tabla de resultados. Cada materia expone `anioPlan` (año de la carrera, desde `sga_elementos_plan.anio_de_cursada`) y la UI muestra la columna **“Año de la carrera”** junto al período.

### Removed
- **Endpoint Hello** (`/api/tesoreria/guarani/hello/test`): se eliminó `HelloTest`. El README y el pipeline de documentación ya no publican `docs/diagrams/hello-endpoint.mmd`.

### Security
- **Cambio incompatible**: ningún endpoint de la API queda público; `/api/tesoreria/guarani/**` ya no responde sin un JWT válido (sólo `/actuator/health`). Los consumidores legacy que no envían token obtienen `401`, salvo el llamado interno de core autenticado con `X-Internal-Token`.
- **Nuevas variables de entorno**: `APP_JWT_JWK_SET_URI` (JWKS de core), `APP_INTERNAL_TOKEN` (token de servicio) y `APP_CORE_BASE_URL` (permisos y catálogos). Ver README.

## [6.3.2] - 2026-11-11

### Fixed
- **Período de las cursadas** (`CursadaGuaraniMapper`): `periodo` y `periodoNombre` salen ahora de `sga_elementos_plan.periodo_de_cursada` del par exacto (`planVersion`, elemento), con la misma regla que `anioPlan`: se usa solo si todas las filas dan un único valor no nulo. Antes salían del período lectivo de la comisión, que en Medicina es anual aunque la materia sea semestral, y todas las cursadas llegaban como `ANUAL`. Si el plan no define un único período, se usa el de la comisión como antes. El mapa de ids no cambia (1 y 103 `ANUAL`; 2 y 4 `PRIMER_SEMESTRE`; 3 y 5 `SEGUNDO_SEMESTRE`; el resto `OTRO`). No cambia el contrato del endpoint.
- **Updated documentation**: `README.md` (badge, descripción y diagrama) y `docs/diagrams/hexagonal-cursada.mmd` muestran la consulta de nombres de período y la regla nueva.
- **Nuevo requisito de esquema**: con `ddl-auto: validate`, la columna `sga_elementos_plan.periodo_de_cursada` tiene que existir. `JpaPeriodoGenericoGuaraniRepository` busca los nombres de los períodos del plan en una consulta aparte.
- **Tests**: `CursadaGuaraniMapperTest` agrega el caso de Medicina (plan versión 219: 202, 205, 207 y 307 en `SEGUNDO_SEMESTRE`; 308 en `PRIMER_SEMESTRE`), el respaldo a la comisión y el período del plan sin traducción. `JpaCursadaGuaraniRepositoryAdapterTest` cubre el par exacto y la consulta de nombres. `CursadaPostgresDevIT.medicinaPlan219TakesTheSemesterFromThePlan` lee las filas reales del plan 219.

## [6.3.1] - 2026-11-01

### Changed
- **Configuración de tests en YAML** (`src/test/resources/application.yml`): `src/test/resources/application.properties` se reemplazó por `application.yml` con el mismo contenido (`tesoreria.audit.mode: "OFF"`), alineado con el formato YAML del resto de la configuración (`src/main/resources/bootstrap.yml`). Sólo afecta a las pruebas: no cambia propiedades de runtime, endpoints, dependencias ni requisitos de despliegue.
- **Documentación**: `README.md` actualiza el badge de versión y la descripción a `6.3.1`, la estructura del proyecto y la sección de auditoría referencian `src/test/resources/application.yml`, y el bloque de badges incorpora Spring Cloud `2025.1.4`, SpringDoc OpenAPI `3.1.1`, PostgreSQL, Consul, Maven, JUnit 5, Docker y GitHub Actions. `.github/workflows/generate-docs.yml` inyecta `docs/diagrams/hexagonal-cursada.mmd` en el sitio generado; el diagrama ya existía desde `6.3.0` pero no estaba en la lista explícita del pipeline.

## [6.3.0] - 2026-10-29

### Added
- **Cursadas por alumno y año académico** (`src/main/java/um/tesoreria/guarani/hexagonal/guarani/cursadas/cursada`): `GET /api/tesoreria/guarani/cursada/documento/{nroDocumento}/anioAcademico/{anioAcademico}` devuelve las inscripciones a cursada vigentes del documento en ese año. Cada fila lleva `responsableAcademica`, `propuesta`, `propuestaNombre`, `planVersion`, `actividadCodigo`, `actividadNombre`, `anioPlan`, `periodo`, `periodoLectivo`, `periodoNombre` y `anioCursada`. Sin alumno o sin cursadas responde `200 []`, nunca `404`.
- **Resolución del documento** con `GetAlumnosByNroDocumentoUseCase` del slice `alumno`, por lo que usa la misma normalización que `alumno/documento/{nroDocumento}`. Se descartan las personas sin alumno.
- **Reglas de lectura**: vigente es `sga_insc_cursada.estado = 'A'` (las bajas se borran de la tabla); `anioAcademico` es `sga_periodos.anio_academico` literal; `periodo` se traduce desde el id de `sga_periodos_genericos` (1 y 103 `ANUAL`; 2 y 4 `PRIMER_SEMESTRE`; 3 y 5 `SEGUNDO_SEMESTRE`; el resto y `null` `OTRO`) y `periodoNombre` conserva el nombre original; `anioPlan` es `sga_elementos_plan.anio_de_cursada` del par exacto (`planVersion`, elemento) y es `null` si no hay filas o los valores difieren.
- **Una fila por clave** `(propuesta, planVersion, actividadCodigo, periodoLectivo)`: si se repite, se conserva la inscripción de menor id y se registra un `WARN` sin datos personales. Con varias responsables académicas en una propuesta se usa la de menor id (`WARN` con el id de la propuesta); sin responsables, `null`. El orden es propuesta, `planVersion`, `actividadCodigo`, `periodoLectivo`.
- **Ocho entidades de solo lectura** sobre `negocio.sga_insc_cursada`, `sga_comisiones`, `sga_periodos_lectivos`, `sga_periodos`, `sga_periodos_genericos`, `sga_elementos`, `sga_elementos_revision` y `sga_elementos_plan`, con dos repositorios Spring Data (métodos derivados y `EntityGraph`; sin `@Query` ni SQL nativo).
- **Tests**: `PeriodoCursadaTest`, `CursadaGuaraniMapperTest`, `GetCursadasByNroDocumentoAndAnioAcademicoUseCaseImplTest`, `JpaCursadaGuaraniRepositoryAdapterTest` y `CursadaGuaraniControllerTest`, cada uno con su ficha `protects / fails_when / no_claim`. `CursadaPostgresDevIT` es una prueba opt-in de solo lectura contra el Postgres de desarrollo: se corre con `GUARANI_DEV_IT=true ./mvnw -Dtest=CursadaPostgresDevIT test` y las variables `APP_*`.

### Changed
- **Nuevo requisito de esquema**: con `ddl-auto: validate`, las ocho tablas anteriores y las columnas mapeadas deben existir en cada ambiente antes de desplegar; si falta una, el servicio no arranca.
- **Updated documentation**: `README.md` (badge, descripción, endpoint, estructura y diagrama) y `docs/diagrams/hexagonal-cursada.mmd` (nuevo). No cambia ningún endpoint existente ni la configuración.

## [6.2.0] - 2026-10-27

### Added
- **Auditoría de requests** (`src/main/java/um/tesoreria/guarani/audit`): `AuditRequestFilter` (registrado con `Ordered.HIGHEST_PRECEDENCE + 10` desde `AuditConfiguration`) captura cada request bajo `/api/tesoreria/guarani` — los `GET` cuando `access-events` está activo y los métodos mutantes cuando `request-events` está activo — y emite un evento `REQUEST` con `operation` (`ACCESS`, `INSERT`, `UPDATE`, `DELETE`), actor (`X-User-Id` o el legacy `X-Usuario-Id`, `X-Usuario-Login`), IP (`X-Forwarded-For` o remota), `correlationId` (`X-Request-Id`, generado si falta), `outcome`, `httpStatus` y `durationMs`. Excluye `/actuator`, `/error`, `/swagger-ui` y `/v3/api-docs`.
- **Auditoría de cambios por JPA**: `AuditEntityListener` y `AuditEventListenerRegistrar` enganchan `POST_INSERT`, `POST_UPDATE` y `POST_DELETE` en la `SessionFactory` y publican un evento `CHANGE` con `entity`, `entityId`, `operation`, `changedFields` y diff escalar en `afterCommit` (no se audita lo que termina en rollback). `AuditDiffBuilder` omite asociaciones y colecciones, normaliza binarios/fechas/enums y descarta el diff marcando `truncated` cuando supera `max-payload-chars`.
- **Enmascaramiento de datos personales** (`AuditDiffBuilder` + `mask-fields`): credenciales y correos se reemplazan por `****`; documento, teléfono, CBU y cuenta conservan sólo los últimos cuatro caracteres.
- **Cola y envío por lote**: `AuditQueue` usa una cola acotada (descarta y cuenta `dropped` al llenarse) y `AuditSender` la drena cada `sender-delay-ms` para enviar `POST {url}/api/tesoreria/auditoria/evento/lote` con header `X-API-Key`, loguear los índices que el servicio informe como rechazados y reintentar hasta `max-attempts` (un intento por ciclo del sender); los lotes con HTTP `400`/`401`/`403`/`422` se descartan.
- **Modos de operación**: `OFF` (no captura), `LOG` (captura y loguea) y `SEND` (cola en memoria + envío HTTP, valor por defecto).
- **Tres nuevas clases de test** (`AuditRequestFilterTest`, `AuditQueueTest`, `AuditDiffBuilderTest`) y `src/test/resources/application.properties`, que fija `tesoreria.audit.mode=OFF` para que las pruebas no encolen eventos.

### Changed
- **Nueva configuración `tesoreria.audit`** en `src/main/resources/bootstrap.yml`, sobrescribible por entorno: `TESORERIA_AUDIT_MODE`, `TESORERIA_AUDIT_REQUEST_EVENTS`, `TESORERIA_AUDIT_ACCESS_EVENTS`, `TESORERIA_AUDIT_CHANGE_EVENTS`, `TESORERIA_AUDIT_URL` (por defecto `http://localhost:8211`), `TESORERIA_AUDIT_API_KEY`, `TESORERIA_AUDIT_QUEUE_CAPACITY`, `TESORERIA_AUDIT_BATCH_SIZE`, `TESORERIA_AUDIT_MAX_ATTEMPTS`, `TESORERIA_AUDIT_SENDER_DELAY_MS`, `TESORERIA_AUDIT_SENDER_INITIAL_DELAY_MS`, `TESORERIA_AUDIT_MAX_PAYLOAD_CHARS`, `TESORERIA_AUDIT_MASK_FIELDS` y `TESORERIA_AUDIT_INCLUDE_PREFIXES`. No se modificó ninguna propiedad existente.
- **Nueva dependencia de runtime con el servicio de auditoría**: con modo `SEND`, `AuditSender` no envía mientras `url` o `api-key` estén vacíos (deja los eventos en la cola y loguea el aviso). Sin outbox, los eventos en vuelo se pierden si el proceso termina.
- **Updated documentation**: `README.md` version badge and description now reflect `6.2.0`; the context and container diagrams include `Servicio de Auditoría`, the project-structure diagrams include the `audit` module, and a new "Auditoría" section documents modes, identity headers, masking, delivery semantics and the `TESORERIA_AUDIT_*` variables. `docs/diagrams/audit-event-flow.mmd` is new and `generate-docs.yml` injects it into the generated site.

## [6.1.3] - 2026-10-23

### Changed
- **Updated Spring Boot** from `4.1.1` to `4.1.2`, **Spring Cloud** from `2025.1.3` to `2025.1.4`, **SpringDoc OpenAPI** from `3.1.0` to `3.1.1` and **JaCoCo** from `0.8.13` to `0.8.15` (`pom.xml`).
- **Instance resolution filters by passing checks** (`src/main/resources/bootstrap.yml`): `spring.cloud.consul.discovery.query-passing: true`, so Feign/LoadBalancer only resolve instances of discovered services whose Consul checks are in `passing` state. Registration (name, tags, readiness path and critical timeout) is unchanged, and no REST contract changed.
- **Updated documentation**: `README.md` version badge and description now reflect `6.1.3`, the technology table lists Spring Boot `4.1.2`, Spring Cloud `2025.1.4` and SpringDoc `3.1.1`, and the Consul registration section documents the `query-passing` instance resolution.

## [6.1.2] - 2026-10-21

### Changed
- **Consul health check** (`src/main/resources/bootstrap.yml`): service registration now advertises `/actuator/health/readiness` as its health check path instead of the default Actuator health endpoint, and `health-check-critical-timeout: 5m` prunes (deregisters) the instance when that check stays critical for five minutes. No REST contract, dependency or runtime requirement changed.
- **Updated documentation**: `README.md` version badge and description now reflect `6.1.2`, and the Consul registration section documents the configured health check path and critical timeout.

## [6.1.1] - 2026-10-19

### Added
- **Second staging deployment target**: the staging pipeline now publishes the built image to a `staging-new` environment in addition to `staging`.

### Changed
- **Matrix staging deployment** (`.github/workflows/deploy-staging.yml`): the `deploy` job runs a `fail-fast: false` matrix over `environment: [staging, staging-new]`, deriving both its self-hosted `runs-on` labels and its GitHub `environment` from the matrix, so the same image is deployed to each target; the job name now includes the target environment.
- **Documented feature gating** (`AGENTS.md`): permissions are centralized in `tesoreria-core-service` (`modulo.accion` keys and the `permisoEfectivo` bundle endpoint), new features must register their key, and no security may be added to existing or legacy endpoints.

## [6.1.0] - 2026-09-14

### Added
- **`NumeroDocumento` domain model** (`alumnos/personaDocumento/domain/model`): splits a Guarani `nro_documento` into `prefijo` (leading letters), `digitos` (numeric part only) and `posfijo` (trailing letters) — prefijo/posfijo uppercased and never `null` — and returns an empty `Optional` when the value carries no digits.
- **Document normalization toward Core**: `CreatePersonalesAdapter` now sends only the numeric part as `nroDocumento` and sets `numeroPrefijo`, `numeroPosfijo` and `guaraniPersona` (Guarani `persona` id) on `personaRel` before the Feign call; `PersonaGuarani` gained `numeroPrefijo`/`numeroPosfijo` fields and `PersonaCoreResponse` gained the `numeroPrefijo`, `numeroPosfijo` and `guaraniPersona` read-back fields.
- **Digits-only fallback lookup** in `JpaAlumnoGuaraniRepositoryAdapter.findAllByNroDocumento()`: when the exact `nro_documento` match returns nothing, retries via the new `PersonaDocumentoGuaraniRepositoryCustom`/`PersonaDocumentoGuaraniRepositoryCustomImpl` (Criteria API + `regexp_replace` on `nro_documento`, no `@Query`); persons without an alumno record are returned as `personaRel`-only results.
- **`CreatePersonalesResponse.esCreado()`** `@JsonIgnore` helper: true only when `result` is `true` and `persona` is not null.
- **Six new unit test classes** covering the personales and preuniversitario use cases, `CreatePersonalesAdapter`, the alumno JPA adapter, `NumeroDocumento` and the custom document repository.

### Changed
- **`CreatePersonalesByNroDocumentoUseCaseImpl`** skips a not-created Core response (logged), enriches with `propuestaGuarani` only when the alumno has a propuesta, and logs a `WARN` when Core echoes prefijo/posfijo/guaraniPersona values different from those sent (deployment-drift guard).
- **`CreatePreuniversitarioByNroDocumentoUseCaseImpl`** only forwards personales responses with `result` true, a returned `alumnoGuarani` and a `propuestaGuarani` with at least one academic responsible; rejected responses are logged and skipped instead of reaching `create/preuniversitario`.
- **Documents without a numeric part are no longer sent to Core**: the adapter short-circuits with a `result=false` response carrying the original alumno.
- **Aligned Core DTO field types** with the Core model: `PersonaCoreResponse.uniqueId` `Integer`→`Long`, `personaId` `Integer`→`BigDecimal`, `primero`/`hpum` `String`→`Byte`; `DomicilioCoreResponse.domicilioId` `Integer`→`Long`, `personaId` `Integer`→`BigDecimal`.
- **Updated documentation**: new README "Normalización del número de documento hacia Core" section with the prefijo/digitos/posfijo table, revised document-endpoint note, and the `create-personales-documento`/`create-preuniversitario-documento` sequence diagrams now show the normalization step, the digits fallback query and the `result`-gated preuniversitario loop.

## [6.0.0] - 2026-09-03

### BREAKING
- **Changed** the filtered proposal-aspira endpoint from `GET /api/tesoreria/guarani/propuestaAspira/propuesta/{propuesta}/ubicacion/{ubicacion}/fechaInscripcionDesde/{fechaDesde}` to `GET /api/tesoreria/guarani/propuestaAspira/propuesta/{propuesta}/ubicacion/{ubicacion}/fechaInscripcionDesde/{fechaDesde}/anio/academico/{anioAcademico}`: `anioAcademico` is now a required path variable and filters by academic year. Clients using the previous path must update their integrations.

### Added
- **Academic-year filter** (`Integer anioAcademico`) propagated through the entire propuestaAspira chain: `PropuestaAspiraGuaraniService`, `GetPropuestaAspirasByPropuestaUbicacionAndFechaInscripcionUseCase`, `PropuestaAspiraGuaraniRepository`, `JpaPropuestaAspiraGuaraniRepositoryAdapter` (with `Integer` → `BigDecimal` conversion, `null`-safe) and `JpaPropuestaAspiraGuaraniRepository`.
- **New unit tests** for the propuestaAspira module covering the service, the use case, the JPA adapter and the JPA repository.

### Changed
- **Renamed** internal operations to match the new contract: `getByPropuestaUbicacionFechaInscripcionAndAnioAcademico` and `findAllByPropuestaAndUbicacionAndFechaInscripcionFromAndAnioAcademico`.
- **Updated Spring Cloud** from `2025.1.2` to `2025.1.3`.
- **Fixed documentation diagrams**: spaced class-diagram annotations (`<< Annotation >>`) in `project-structure.mmd` to avoid HTML-viewer corruption, updated the proposal-aspira controller contract, corrected the collection/single-resource endpoint notes to match the implemented controllers, and repaired the return chain in `academic-proposal-endpoints.mmd`. Updated `README.md` (version badge, SpringDoc `3.1.0`).

## [5.1.1] - 2026-08-27

### Changed
- **Updated Spring Boot** from `4.1.0` to `4.1.1`.

### Added
- **GitHub Actions workflows** for automated deployment to `develop` and `staging` environments, including verification, Docker image build/push, and deployment steps.

## [5.1.0] - 2026-08-18

### Added
- **Restored preuniversitario creation by document**: the endpoint `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/create/{nroDocumento}` now sends each created personales response to `tesoreria-core-service` and returns the successfully created preuniversitarios.
- **Enriched personales responses** with the related `propuestaGuarani`, including its academic responsibility relationships.

### Changed
- **Updated** the Feign contract for `POST /api/tesoreria/core/guarani/alumno/create/preuniversitario` to receive `CreatePersonalesResponse`.

## [5.0.0] - 2026-08-11

### BREAKING
- **Changed** the response of `GET /api/tesoreria/guarani/alumno/generate/personales/create/{nroDocumento}` from `Boolean` to `List<CreatePersonalesResponse>`; each item carries `result`, the original `alumnoGuarani`, the `persona` and the `domicilio` created in the core service. Clients consuming the previous boolean response must update their integrations.
- **Changed** the internal Feign contract with `tesoreria-core-service`: `POST /api/tesoreria/core/guarani/alumno/create/personales` now returns `CreatePersonalesResponse` instead of `Boolean`, and `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas` was removed; the core service must expose the new response contract.

### Added
- **New DTOs** `CreatePersonalesResponse`, `PersonaCoreResponse` and `DomicilioCoreResponse` to carry the personales, persona and domicilio created in the core service.
- **Logging** of the created personales list via `Jsonifier` in `CreatePersonalesByNroDocumentoUseCaseImpl`.

### Removed
- **CreatePreuniversitarioUseCase** and its implementation: the reusable preuniversitario creation flow (detection requests, chequera unmarking, batch processing) is no longer available.
- **CheckAllToUnmarkSendedUseCase** and its implementation: the Feign call to `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas` was removed.
- **AlumnoDeteccionRequest** DTO, the request model used by the preuniversitario/desmarcar flow.
- **AlumnoGuaraniClient.desmarcarEnviados()** Feign operation.

### Changed
- **Preuniversitario creation by document** (`GET /api/tesoreria/guarani/alumno/generate/preuniversitario/create/{nroDocumento}`) now delegates to `CreatePersonalesByNroDocumentoUseCase`: it returns an empty list when no alumnos are found, and the preuniversitario creation loop is not yet restored (the non-empty path currently returns `null`).

## [4.0.0] - 2026-08-10

### BREAKING
- **Renamed** `GET /api/tesoreria/guarani/alumno/generate/personales/documento/{nroDocumento}` to `GET /api/tesoreria/guarani/alumno/generate/personales/create/{nroDocumento}`; clients using the previous path must update their integrations.
- **Renamed** `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/documento/{nroDocumento}` to `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/create/{nroDocumento}`; clients using the previous path must update their integrations.
- **Removed** `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/test`, the manual trigger of the preuniversitario scheduler.

### Removed
- **ProcessNextPreuniversitarioUseCase** and its implementation: the scheduled batch that selected alumnos by propuesta tipo `204` with inscription date within the last 15 days and created preuniversitarios via Feign is no longer available.
- **AlumnoGuaraniService.processNextInscripcion()**, the service method that delegated to the removed use case.
- **Scheduled preuniversitario processing**: `AlumnoGuaraniScheduler.generatePreuniversitarios()` no longer performs any work; its invocation of the service is commented out.

## [3.0.0] - 2026-08-05

### BREAKING
- **Changed** `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/documento/{nroDocumento}` from `POST` to `GET`; clients using the previous HTTP method must update their integrations.

### Added
- **New endpoint** `GET /api/tesoreria/guarani/alumno/generate/personales/documento/{nroDocumento}` to create personales for all alumnos matching a document number.
- **New Feign operation** `POST /api/tesoreria/core/guarani/alumno/create/personales` delegated through `CreatePersonalesPort` and `CreatePersonalesByNroDocumentoUseCase`.

### Changed
- **Preuniversitario creation by document** now exposes the current `GET` contract and remains delegated through the existing reusable creation use case.

## [2.1.0] - 2026-08-04

### Added
- **New proposal-offer module** backed by `negocio.sga_propuestas_oferta`, including hexagonal domain, JPA persistence, mappings, and REST responses.
- **New endpoint** `GET /api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}` to query proposal offers by location.
- **New endpoint** `GET /api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}/propuestaTipo/204` to query proposal offers for proposal type `204` at a location.
- **Enriched alumno responses** with the related persona, principal document, contacts, and presented requirements of type `4`.

### Changed
- **Alumno lookup by document** now queries matching person documents directly and loads the related person graph with an entity graph and batched collections.
- **Proposal-offer responses** include the related proposal data.

## [2.0.0] - 2026-08-02

### BREAKING
- **Removed** `GET /api/tesoreria/guarani/propuestaAspira/`, the unfiltered collection endpoint; filtered queries must use the proposal, location, and inscription-date endpoint.
- **Moved** the `ubicacion` implementation under the `academicas` package and changed its repository contract to support filtering by location type.

### Added
- **New academic reference modules** for `ResponsableAcademica` and `UbicacionTipo`, including JPA persistence, domain mappings, and REST endpoints.
- **New endpoint** `GET /api/tesoreria/guarani/ubicacion/tipo/{ubicacionTipo}` to query locations by type.
- **New proposal/responsible-academic module** with:
  - `GET /api/tesoreria/guarani/propuestaResponsableAcademica/responsableAcademica/{responsableAcademica}`
  - `GET /api/tesoreria/guarani/propuestaResponsableAcademica/responsableAcademica/preuniversitario/{responsableAcademica}`
- **New filtered proposal-aspira endpoint** `GET /api/tesoreria/guarani/propuestaAspira/propuesta/{propuesta}/ubicacion/{ubicacion}/fechaInscripcionDesde/{fechaDesde}`.
- **Expanded response relationships** for alumno, propuesta, propuesta aspira, ubicación, and propuesta-responsable-académica data.

### Changed
- **Preuniversitario creation** now carries the alumno identifier in detection requests and removes redundant persistence fields from the alumno mapping path.
- **Application packages** now group academic and proposal modules consistently under `academicas` and `propuestas`.

## [1.1.0] - 2026-07-28

### Added
- **New endpoint `GET /api/tesoreria/guarani/requisito/tipo/{requisitoTipo}`** to query requisitos by tipo:
  - New `GetRequisitosByTipoUseCase` interface + implementation
  - New repository method `findByRequisitoTipo` in `RequisitoGuaraniRepository` and adapter
  - Wired through `RequisitoGuaraniService.getByRequisitoTipo()` and controller method
- **Expanded preuniversitario filter range**: requisito filter expanded from single value `1024` to range `>= 1024 && <= 1028` in `CreatePreuniversitarioUseCaseImpl`

### Changed
- **Preuniversitario scheduler now time-restricted**: changed from `@Scheduled(fixedRate = 600000)` to `@Scheduled(cron = "0 0/10 21-23,0-7 * * *", zone = "America/Argentina/Mendoza")` — runs every 10 minutes only during nighttime hours (21:00-07:59 Mendoza time) to reduce load during peak hours

## [1.0.0] - 2026-07-26

### BREAKING
- **Major package restructuring of all hexagonal modules** into grouped namespaces:
  - `alumno/` → `alumnos/alumno/`
  - `persona/` → `alumnos/persona/`
  - `personaContacto/` → `alumnos/personaContacto/`
  - `personaDocumento/` → `alumnos/personaDocumento/`
  - `propuesta/` → `propuestas/propuesta/`
  - `propuestaTipo/` → `propuestas/propuestaTipo/`
  - `propuestaAspira/` → `propuestas/propuestaAspira/`
  - `requisito/` → `requisitos/requisito/`
  - `requisitoPresentado/` → `requisitos/requisitoPresentado/`
  - `ubicacion/` remains at `ubicacion/`

### Added
- **New hexagonal module `RequisitoTipoGuarani`:**
  - Domain model (`RequisitoTipoGuarani`), dual use cases (getAll + getById), service, JPA repository adapter, REST controller (`GET /api/tesoreria/guarani/requisitoTipo/`, `GET /api/tesoreria/guarani/requisitoTipo/{requisitoTipo}`)
  - Custom exception `RequisitoTipoGuaraniException`
  - Entity mapped to `negocio.sga_requisitos_tipos` with fields: `requisitoTipo`, `nombre`, `descripcion`, `regla`, `publico`, `icono`
- **New use case `GetAlumnosByPropuestaTipoAndFechaInscripcionUseCase`:**
  - Queries alumnos by propuesta tipo and fecha inscripcion after a given date
  - New repository `JpaAlumnoGuaraniByFechaRepository` with derived query `findByPropuestaRel_PropuestaTipoAndPropuestaAspiraRel_FechaInscripcionAfter`
- **New endpoint `GET /api/tesoreria/guarani/alumno/propuestaTipo/{propuestaTipo}/fechaLimite/{fechaLimite}`** to query alumnos by propuesta tipo and inscription date limit
- **Added `requisitoTipoRel` field** to `RequisitoGuarani` domain model and `RequisitoGuaraniEntity` (`@OneToOne` to `RequisitoTipoGuaraniEntity`)
- Enhanced `RequisitoGuaraniDtoMapper` and `RequisitoGuaraniResponse` with `requisitoTipoRel` mapping

### Changed
- **Preuniversitario scheduler now filters by fecha limite**: `ProcessNextPreuniversitarioUseCaseImpl` queries alumnos using `GetAlumnosByPropuestaTipoAndFechaInscripcionUseCase` with a 15-day limit (`LocalDate.now().minusDays(15)`)
- **PersonaGuaraniDtoMapper filters `requisitosPresentados`** to only include requisitos where `requisitoRel.requisitoTipo == 4`
- All package declarations and imports updated across 219 files to reflect new namespace structure

## [0.9.0] - 2026-07-06

### Added
- **New hexagonal module `PropuestaAspiraGuarani`:**
  - Domain model, dual use cases (getById + getAll), service, JPA repository adapter, REST controller
  - New endpoints: `GET /api/tesoreria/guarani/propuestaAspira/` and `GET /api/tesoreria/guarani/propuestaAspira/{propuestaAspira}`
  - Custom exception `PropuestaAspiraGuaraniException`
  - Entity mapped to `negocio.sga_propuestas_aspira`
- **New endpoint `POST /api/tesoreria/guarani/alumno/generate/preuniversitario/documento/{nroDocumento}`** to create preuniversitarios by document number:
  - New `CreatePreuniversitarioByNroDocumentoUseCase` interface + implementation filters alumnos by propuesta tipo 204 and delegates creation
- **New `CreatePreuniversitarioUseCase`** extracted preuniversitario creation logic from `ProcessNextPreuniversitarioUseCaseImpl` for reuse
- **Added `propuestaAspiraRel` field** to `AlumnoGuarani` domain model and `AlumnoGuaraniEntity` (`@OneToOne` to `PropuestaAspiraGuaraniEntity`)
- New documentation diagram `create-preuniversitario-documento.mmd` describing the preuniversitario-by-document flow

### Changed
- **Refactored `ProcessNextPreuniversitarioUseCaseImpl`** to delegate to `CreatePreuniversitarioUseCase` instead of inlining the creation logic
- Removed redundant debug log from `JpaAlumnoGuaraniRepositoryAdapter.findAllByPropuestaTipo()`
- Updated architecture diagrams, project structure, and endpoint tables to reflect new module

## [0.8.0] - 2026-07-03

### Added
- **New endpoint `GET /api/tesoreria/guarani/alumno/documento/{nroDocumento}`** to query alumnos by document number:
  - New `GetAlumnosByNroDocumentoUseCase` interface + implementation
  - New repository method `findAllByNroDocumento` with JPA query joining `personaRel.documentoPrincipalRel`
  - New `JpaAlumnoGuaraniRepositoryAdapter.findAllByNroDocumento()`
  - Wired through `AlumnoGuaraniService.getAllByNroDocumento()` and controller method
  - Returns `List<AlumnoGuaraniResponse>` via `AlumnoGuaraniDtoMapper`
- Added `GetAlumnosByNroDocumentoUseCase` dependency to `AlumnoGuaraniService`

### Changed
- Version bumped from `0.7.1` to `0.8.0`
- Updated project structure diagram to include the new controller method

## [0.7.1] - 2026-07-03

### Changed
- **Preuniversitario processing now logs alumnos with requisito 1024** before filtering: `ProcessNextPreuniversitarioUseCaseImpl` separates alumnos whose `personaRel.requisitosPresentados` contain `RequisitoGuarani` id `1024`, logs them via `Jsonifier`, then removes them from the processing queue (replaced `removeIf` with `filter` + `removeAll`)
- Version bumped from `0.7.0` to `0.7.1`
- Updated scheduler preuniversitario diagram (`scheduler-preuniversitario.mmd`) to reflect the new logging step

## [0.7.0] - 2026-07-02

### Added
- **New hexagonal module `RequisitoGuarani`:**
  - Domain model, dual use cases (getAll + getById), service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/requisito/`, `GET /api/tesoreria/guarani/requisito/{requisito}`)
  - Custom exception `RequisitoGuaraniException`
- **New hexagonal module `RequisitoPresentadoGuarani`:**
  - Domain model with `@OneToOne` relationship to `RequisitoGuarani`, dual use cases (getAll + getById), service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/requisitoPresentado/`, `GET /api/tesoreria/guarani/requisitoPresentado/{requisitoPresentado}`)
  - Custom exception `RequisitoPresentadoGuaraniException`
- **Extended `PersonaGuarani`** with `requisitosPresentados` relationship: domain model, entity (`@OneToMany`), mappers, and response DTO now include `requisitosPresentados` collection

### Changed
- **Batch preuniversitario processing increased** from 10 to 50 alumnos per cycle in `ProcessNextPreuniversitarioUseCaseImpl`
- **New requisito filter in preuniversitario pipeline:** alumnos whose `personaRel.requisitosPresentados` contain a `RequisitoGuarani` with id `1024` (promedio >= 8 en secundaria) are now excluded from processing

## [0.6.0] - 2026-06-25

### BREAKING
- **Renamed fields in domain models, DTOs, and API responses:**
  - `AlumnoGuarani.alumnoId` → `alumno` (affects JSON response key)
  - `PersonaGuarani.personaId` → `persona`
  - `PropuestaGuarani.propuestaId` → `propuesta`
  - `PropuestaTipoGuarani.propuestaTipoId` → `propuestaTipo`
  - `UbicacionGuarani.ubicacionId` → `ubicacion`
  - All corresponding mappers, response DTOs, and entity converters updated
- **Removed `CheckAllToUnmarkSendedUseCase` from `AlumnoGuaraniService`** — the use case is now used only internally by `ProcessNextPreuniversitarioUseCaseImpl`; removed `checkAllAlumnosWithoutChequera()` public method from the service layer

### Added
- **New test endpoint** `GET /api/tesoreria/guarani/alumno/generate/preuniversitario/test` in `AlumnoGuaraniController` for manual scheduler trigger
- **Batch preuniversitario processing:** `ProcessNextPreuniversitarioUseCaseImpl` now processes up to 10 pending alumnos per cycle (previously only the first one), with per-alumno error handling via try-catch
- **`alumno` field to `AlumnoDeteccionRequest`** for tracking the original alumno ID through the pipeline
- **`@ConditionalOnProperty` on `AlumnoGuaraniScheduler`** controlled by `app.testing` property (default: enabled)
- **`app.testing` property** in `bootstrap.yml` (env var `APP_TESTING`, default `false`) to disable scheduler during integration tests

### Changed
- Version bumped from `0.5.0` to `0.6.0`
- **Scheduler interval reduced** from `60000ms` (1 min) to `600000ms` (10 min) to reduce load on `tesoreria-core-service`
- **Preuniversitario processing flow:** now filters out already-processed alumnos after desmarcar call, then iterates over first 10 pending ones calling `createPreuniversitario` individually
- `JpaAlumnoGuaraniRepositoryAdapter.findAllByPropuestaTipo()` returns mutable list (`Collectors.toList()` instead of `.toList()`)
- Updated architecture and sequence diagrams in `docs/diagrams/` to reflect new field names, batch processing, and scheduler interval

## [0.5.0] - 2026-06-23

### Added
- **Scheduled preuniversitario processing:**
  - `@EnableScheduling` in `GuaraniConfiguration` to enable task scheduling
  - New `AlumnoGuaraniScheduler` with `@Scheduled(fixedRate = 60000)` for periodic preuniversitario processing
  - `ProcessNextPreuniversitarioUseCase` + implementation: queries alumnos by propuesta tipo 204, builds detection requests, filters already-processed ones, and processes first pending alumno
  - `CheckAllToUnmarkSendedUseCase` + implementation: delegates to Feign client to unmark already-sent alumnos
- **New Feign client `AlumnoGuaraniClient`** targeting `tesoreria-core-service` with endpoints:
  - `POST /api/tesoreria/core/guarani/alumno/create/preuniversitario`
  - `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas`
- **New DTO `AlumnoDeteccionRequest`** with fields: ubicacion, propuesta, nroDocumento, tipoDocumento, pendiente
- **New utility class `Jsonifier`** for JSON serialization with pretty-print support and fluent builder API
- **`AlumnoGuarani.jsonify()`** method using Jsonifier for domain model debugging
- **`@Transactional(readOnly = true)`** on `JpaAlumnoGuaraniRepositoryAdapter.findAllByPropuestaTipo()`
- New documentation diagram `scheduler-preuniversitario.mmd` describing the scheduler flow

### Changed
- Version bumped from `0.4.0` to `0.5.0`
- Restored default Spring Boot logging (removed exclusion of `spring-boot-starter-logging`)
- Updated architecture diagrams (context, container, project structure) to reflect new components (`tesoreria-core-service`, scheduler, Feign client)
- Documentation pipeline (`generate-docs.yml`): added injection for the new scheduler sequence diagram
- Updated `README.md` with new scheduler section, updated diagrams, and project structure tree

## [0.4.0] - 2026-06-20

### Added
- **New hexagonal module `PersonaContactoGuarani`:**
  - Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/personaContacto/{personaContacto}`)
  - Custom exception `PersonaContactoGuaraniException`
- **New hexagonal module `PersonaDocumentoGuarani`:**
  - Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/personaDocumento/{documento}`)
  - Custom exception `PersonaDocumentoGuaraniException`
- **New hexagonal module `PropuestaTipoGuarani`:**
  - Domain model, dual use cases (getAll + getById), service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/propuestaTipo/`, `GET /api/tesoreria/guarani/propuestaTipo/{propuestaTipo}`)
  - Custom exception `PropuestaTipoGuaraniException`
- **New hexagonal module `TipoDocumentoGuarani`:**
  - Domain model, dual use cases (getAll + getById), service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/tipoDocumento/`, `GET /api/tesoreria/guarani/tipoDocumento/{tipoDocumento}`)
  - Custom exception `TipoDocumentoGuaraniException`
- **AlumnoGuarani**: new endpoint `GET /api/tesoreria/guarani/alumno/propuestaTipo/{propuestaTipo}` to query alumnos by propuesta tipo, with `GetAlumnosByPropuestaTipoUseCase`
- **AlumnoGuaraniEntity**: added JPA `@OneToOne` relationships to `PersonaGuaraniEntity`, `PropuestaGuaraniEntity`, `UbicacionGuaraniEntity`
- **AlumnoGuarani domain model**: added `personaRel`, `propuestaRel`, `ubicacionRel` fields
- **PersonaGuarani domain model**: extended with `personaContactos`, `personaDocumentos` collections
- **PropuestaGuarani**: new collection endpoint `GET /api/tesoreria/guarani/propuesta/` with `GetAllPropuestasUseCase`
- **UbicacionGuarani**: new collection endpoint `GET /api/tesoreria/guarani/ubicacion/` with `GetAllUbicacionesUseCase`
- New documentation diagram `hexagonal-collection-endpoint.mmd` describing the collection endpoint flow

### Changed
- Version bumped from `0.3.0` to `0.4.0`
- Documentation pipeline (`generate-docs.yml`): added injection for the new collection sequence diagram
- Updated `project-structure.mmd`, `container.mmd`, and endpoint notes in sequence diagrams to reflect new modules

## [0.3.0] - 2026-06-18

### Added
- New hexagonal architecture modules:
  - **AlumnoGuarani**: Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/alumno/{alumno}`)
  - **PersonaGuarani**: Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/persona/{persona}`)
  - **PropuestaGuarani**: Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/propuesta/{propuesta}`)
  - **UbicacionGuarani**: Domain model, use case, service, JPA adapter, REST controller (`GET /api/tesoreria/guarani/ubicacion/{ubicacion}`)
- Spring Data JPA with PostgreSQL support (`spring-boot-starter-data-jpa`, `postgresql`)
- Lombok dependency for boilerplate reduction

### Changed
- Upgraded Spring Boot from `4.0.7` to `4.1.0`
- Upgraded Spring Cloud from `2025.1.1` to `2025.1.2`
- Upgraded SpringDoc OpenAPI from `3.0.2` to `3.0.3`
- Updated Consul discovery tags from `tesoreria,report` to `tesoreria,guarani`
- Added PostgreSQL datasource configuration in `bootstrap.yml`
- Added JPA/Hibernate configuration with `ddl-auto: validate`
- Disabled context load test (`@Disabled`) as it now requires PostgreSQL

## [0.2.0] - 2026-06-12

### Added
- New REST controller `HelloTest` with endpoint `GET /api/tesoreria/guarani/hello/test` for service health verification
- GitHub Actions CI/CD pipeline (`maven.yml`) with SonarCloud analysis, Docker image build and push
- GitHub Actions documentation pipeline (`generate-docs.yml`) with Mermaid diagram injection and GitHub Pages deployment

## [0.1.0] - 2026-06-12

### Added
- Initial project scaffold with Spring Boot 4.0.7 and Java 25
- Spring Cloud 2025.1.1 integration with Consul service discovery (`tesoreria-guarani-service`)
- OpenFeign declarative HTTP client support for inter-service communication
- Caffeine caching abstraction for high-performance in-memory caching
- OpenAPI 3.0 / Swagger UI documentation via SpringDoc 3.0.2
- Spring Boot Actuator for health checks and monitoring
- Bean Validation (`spring-boot-starter-validation`)
- Bootstrap configuration support with `bootstrap.yml`
- Custom ASCII banner (`banner.txt`)
- Docker multi-stage build (Maven 3 + Eclipse Temurin JDK 25) with non-root user
- Maven Wrapper (`mvnw`) for build reproducibility
- AGPL v3 license
- Context load integration test
