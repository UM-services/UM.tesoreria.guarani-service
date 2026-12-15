# UM.tesoreria.guarani-service

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-25-orange)](https://openjdk.org/projects/jdk/25/)
[![License: AGPL v3](https://img.shields.io/badge/License-AGPL%20v3-blue.svg)](LICENSE)
[![Version](https://img.shields.io/badge/version-7.0.1-blue)](pom.xml)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-cloud)
[![SpringDoc OpenAPI](https://img.shields.io/badge/SpringDoc-3.3.0-85EA2D?logo=swagger&logoColor=black)](https://springdoc.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Consul](https://img.shields.io/badge/Consul-F24C53?logo=hashicorp&logoColor=white)](https://developer.hashicorp.com/consul)
[![Maven](https://img.shields.io/badge/Maven-3-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](https://github.com/features/actions)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Caffeine](https://img.shields.io/badge/Caffeine-blue)](https://github.com/ben-manes/caffeine)

Microservicio de tesorería integrado con el sistema Guarani (v7.0.1). Proporciona APIs REST para la gestión de alumnos, personas, contactos de personas, documentos de personas, propuestas, ofertas de propuestas, tipos de propuestas, propuestas aspiras, responsables académicas, cursadas por alumno y año académico, matriculados por facultad, sede y ciclo lectivo, insumo de arancel de grado, ubicaciones y tipos de ubicación, requisitos, requisitos presentados y tipos de requisitos, con persistencia JPA/PostgreSQL, registro en Consul, comunicación Feign con otros microservicios, seguridad JWT con permisos efectivos de core, creación de personales y preuniversitarios por documento, auditoría de requests y cambios, y documentación OpenAPI.

## Arquitectura

### Diagrama de Contexto

```mermaid
C4Context
    title System Context - Tesoreria Guarani Service

    Person(user, "Usuario", "Consume APIs del servicio de tesorería")

    System(guarani, "Tesoreria Guarani Service", "Microservicio de tesorería para el sistema Guarani")

    System_Ext(consul, "HashiCorp Consul", "Service discovery y registro")
    System_Ext(feign_clients, "Servicios Internos", "Otros microservicios (Feign clients)")
    System_Ext(postgresql, "PostgreSQL", "Base de datos relacional (esquema negocio)")
    System_Ext(core, "Tesoreria Core Service", "Procesamiento y gestión de personales")
    System_Ext(audit, "Servicio de Auditoría", "Almacenamiento de eventos de auditoría")

    Rel(user, guarani, "Consulta endpoints REST", "HTTP/JSON")
    Rel(guarani, consul, "Registro y descubrimiento", "HTTP/8500")
    Rel(guarani, feign_clients, "Comunicación interna", "HTTP/OpenFeign")
    Rel(guarani, postgresql, "Persistencia JPA", "JDBC/5432")
    Rel(guarani, core, "JWKS, permisos, catálogos, personales y preuniversitarios", "HTTP/Feign")
    Rel(guarani, audit, "Envío de eventos de auditoría", "HTTP/JSON")
```

### Diagrama de Contenedores

```mermaid
C4Container
    title Container Diagram - Tesoreria Guarani Service

    Person(user, "Usuario", "Consume APIs")

    System_Boundary(guarani, "Tesoreria Guarani Service") {
        Container(api, "API REST", "Spring Boot, Tomcat", "Expone endpoints REST en puerto 8080")
        Container(security, "Seguridad", "Spring Security + OAuth2 Resource Server", "Valida JWT contra el JWKS de core, permisos efectivos y token interno")
        Container(controller, "Controllers", "Spring MVC", "Maneja solicitudes HTTP")
        Container(service, "Services", "Java", "Lógica de negocio")
        Container(hexagonal, "Hexagonal Modules", "Java", "Alumnos, academicas, cursadas, matriculados, arancel, propuestas y requisitos")
        Container(jpa, "JPA Repositories", "Spring Data JPA", "Persistencia y mapeo ORM")
        Container(client, "Feign Clients", "OpenFeign", "Clientes HTTP declarativos (tesoreria-core-service)")
        Container(cache, "Cache Layer", "Caffeine", "Caché en memoria")
        Container(scheduler, "Scheduler", "Spring @Scheduled", "Procesamiento programado de preuniversitarios (deshabilitado)")
        Container(audit, "Auditoría", "Spring Filter + Hibernate Listeners", "Captura requests y cambios de entidades; cola en memoria y envío por lote")
        Container(openapi, "API Docs", "SpringDoc OpenAPI", "Documentación Swagger UI")
    }

    System_Ext(consul, "Consul", "Service discovery :8500")
    System_Ext(internal_svc, "Servicios Internos", "Microservicios del ecosistema")
    System_Ext(postgresql, "PostgreSQL", "Base de datos (esquema negocio)")
    System_Ext(audit_svc, "Servicio de Auditoría", "Almacenamiento de eventos :8211")

    Rel(user, api, "HTTP", "REST/JSON")
    Rel(api, security, "Autentica y autoriza", "JWT / X-Internal-Token")
    Rel(api, controller, "Enrutamiento")
    Rel(api, audit, "Filtra cada request")
    Rel(controller, hexagonal, "Delega a módulos")
    Rel(controller, service, "Llamadas")
    Rel(security, internal_svc, "Permisos, catálogos y JWKS en core", "HTTP/REST")
    Rel(hexagonal, jpa, "Persistencia")
    Rel(service, client, "Invocación")
    Rel(service, cache, "Cache consultas")
    Rel(jpa, audit, "Eventos de cambio en afterCommit")
    Rel(client, internal_svc, "HTTP/Feign")
    Rel(jpa, postgresql, "JDBC", "5432")
    Rel(audit, audit_svc, "POST /api/tesoreria/auditoria/evento/lote", "HTTP/JSON")
```

### Diagrama de Secuencia — Endpoints Hexagonales

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as REST Controller
    participant Service as Application Service
    participant UseCase as Use Case
    participant JPA as JPA Repository Adapter
    participant DB as PostgreSQL

    User->>REST: GET /api/tesoreria/guarani/{recurso}/{id}
    REST->>Service: getBy{Id}(id)
    Service->>UseCase: getBy{Id}(id)
    UseCase->>JPA: findBy{Id}(id)
    JPA->>DB: SELECT * FROM table WHERE id=?
    DB-->>JPA: Entity
    JPA->>JPA: mapper::toDomain(entity)
    JPA-->>UseCase: Domain model
    UseCase-->>Service: Domain model
    Service-->>REST: Domain model
    REST->>REST: mapper::toResponse(domain)
    REST-->>User: 200 OK DTO
    Note over REST,DB: Aplica a alumno, persona, personaContacto, personaDocumento, propuesta, propuestaTipo, propuestaAspira, tipoDocumento, ubicacion, requisito, requisitoPresentado y requisitoTipo
```

### Diagrama de Secuencia — Endpoints Hexagonales (Colección)

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as REST Controller
    participant Service as Application Service
    participant UseCase as Use Case
    participant JPA as JPA Repository Adapter
    participant DB as PostgreSQL

    User->>REST: GET /api/tesoreria/guarani/{recurso}/
    REST->>Service: getAll{Recursos}()
    Service->>UseCase: getAll{Recursos}()
    UseCase->>JPA: findAll()
    JPA->>DB: SELECT * FROM table
    DB-->>JPA: List~Entity~
    JPA->>JPA: stream().map(mapper::toDomain)
    JPA-->>UseCase: List~Domain~
    UseCase-->>Service: List~Domain~
    Service-->>REST: List~Domain~
    REST->>REST: stream().map(mapper::toResponse)
    REST-->>User: 200 OK List~DTO~
    Note over REST,DB: Actualmente implementado en propuesta, propuestaTipo, tipoDocumento, ubicacion, ubicacionTipo, responsableAcademica, requisito, requisitoPresentado y requisitoTipo
```

### Diagrama de Secuencia — Crear Preuniversitario por Documento

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as AlumnoGuaraniController
    participant Service as AlumnoGuaraniService
    participant CBNUC as CreatePreuniversitarioByNroDocumento UseCase
    participant PersonalesUC as CreatePersonalesByNroDocumento UseCase
    participant GetUC as GetAlumnosByNroDocumento UseCase
    participant JPA as JPA Repository Adapter
    participant DB as PostgreSQL
    participant Port as CreatePersonalesPort
    participant Adapter as CreatePersonalesAdapter
    participant Feign as AlumnoGuaraniClient
    participant Core as Tesoreria Core Service

    User->>REST: GET /api/tesoreria/guarani/alumno/generate/preuniversitario/create/{nroDocumento}
    REST->>Service: createPreuniversitarioByNroDocumento(nroDocumento)
    Service->>CBNUC: createPreuniversitarioByNroDocumento(nroDocumento)
    CBNUC->>PersonalesUC: createPersonalesByNroDocumento(nroDocumento)
    PersonalesUC->>GetUC: getByNroDocumento(nroDocumento)
    GetUC->>JPA: findAllByNroDocumento(nroDocumento)
    JPA->>DB: SELECT por nro_documento exacto y, si no hay coincidencia, por los digitos
    DB-->>JPA: List~AlumnoGuaraniEntity~
    JPA-->>GetUC: List~AlumnoGuarani~
    GetUC-->>PersonalesUC: List~AlumnoGuarani~
    loop For each alumno
        PersonalesUC->>Port: createPersonales(alumno)
        Port->>Adapter: createPersonales(alumno)
        Adapter->>Adapter: separa prefijo, digitos y posfijo del nroDocumento
        Adapter->>Feign: createPersonales(alumno normalizado)
        Feign->>Core: POST /api/tesoreria/core/guarani/alumno/create/personales
        Core-->>Feign: CreatePersonalesResponse
        Feign-->>Adapter: CreatePersonalesResponse
        Adapter-->>Port: CreatePersonalesResponse
        Port-->>PersonalesUC: CreatePersonalesResponse
    end
    PersonalesUC-->>CBNUC: List~CreatePersonalesResponse~
    loop For each personales response con result verdadero
        CBNUC->>Feign: createPreuniversitario(response)
        Feign->>Core: POST /api/tesoreria/core/guarani/alumno/create/preuniversitario
        Core-->>Feign: AlumnoGuarani
        Feign-->>CBNUC: AlumnoGuarani
    end
    CBNUC-->>Service: List~AlumnoGuarani~
    Service-->>REST: List~AlumnoGuarani~
    REST->>REST: stream().map(mapper::toResponse)
    REST-->>User: 200 OK List~AlumnoGuaraniResponse~
```

### Diagrama de Secuencia — Crear Personales por Documento

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as AlumnoGuaraniController
    participant Service as AlumnoGuaraniService
    participant UseCase as CreatePersonalesByNroDocumento UseCase
    participant GetUC as GetAlumnosByNroDocumento UseCase
    participant JPA as JPA Repository Adapter
    participant DB as PostgreSQL
    participant Port as CreatePersonalesPort
    participant Adapter as CreatePersonalesAdapter
    participant Feign as AlumnoGuaraniClient
    participant Core as Tesoreria Core Service

    User->>REST: GET /api/tesoreria/guarani/alumno/generate/personales/create/{nroDocumento}
    REST->>Service: createPersonalesByNroDocumento(nroDocumento)
    Service->>UseCase: createPersonalesByNroDocumento(nroDocumento)
    UseCase->>GetUC: getByNroDocumento(nroDocumento)
    GetUC->>JPA: findAllByNroDocumento(nroDocumento)
    JPA->>DB: SELECT por nro_documento exacto y, si no hay coincidencia, por los digitos
    DB-->>JPA: List~AlumnoGuaraniEntity~
    JPA-->>GetUC: List~AlumnoGuarani~
    GetUC-->>UseCase: List~AlumnoGuarani~
    loop For each alumno
        UseCase->>Port: createPersonales(alumno)
        Port->>Adapter: createPersonales(alumno)
        Adapter->>Adapter: separa prefijo, digitos y posfijo del nroDocumento
        Adapter->>Feign: createPersonales(alumno normalizado)
        Feign->>Core: POST /api/tesoreria/core/guarani/alumno/create/personales
        Core-->>Feign: CreatePersonalesResponse con persona
        Feign-->>Adapter: CreatePersonalesResponse
        Adapter-->>Port: CreatePersonalesResponse
        Port-->>UseCase: CreatePersonalesResponse
        UseCase->>UseCase: valida result y persona, completa propuestaGuarani y verifica prefijo/posfijo
    end
    UseCase-->>Service: List~CreatePersonalesResponse~
    Service-->>REST: List~CreatePersonalesResponse~
    REST-->>User: 200 OK List~CreatePersonalesResponse~
```

### Normalización del número de documento hacia Core

En Guarani (`negocio.mdp_personas_documentos.nro_documento`) conviven documentos con letras, por ejemplo
`AA1234567` o `1234567B`. Core guarda la persona con `per_id` numérico y, además, las columnas
`numero_prefijo`, `numero_posfijo` y `guarani_persona`. El reparto que hace este servicio, en
`NumeroDocumento` (`alumnos/personaDocumento/domain/model`), es:

| Valor en Guarani | `nroDocumento` enviado | `numeroPrefijo` | `numeroPosfijo` |
|---|---|---|---|
| `1234567` | `1234567` | `""` | `""` |
| `AA1234567` | `1234567` | `AA` | `""` |
| `1234567B` | `1234567` | `""` | `B` |
| `12.345.678-X` | `12345678` | `""` | `X` |
| `ABC` | no se envía a Core: se devuelve `result=false` y se loguea | — | — |

Reglas: las letras iniciales van al prefijo, las finales al posfijo (ambos en mayúsculas y nunca `null`),
y del medio se conservan sólo dígitos. `personaRel.persona` viaja siempre para que Core lo registre en
`guarani_persona`. A la vuelta se leen `uniqueId`, `personaId` (`BigDecimal`), `documentoId`,
`numeroPrefijo`, `numeroPosfijo` y `guaraniPersona` desde `PersonaCoreResponse`; si Core devuelve valores
distintos a los enviados se registra un `WARN` de despliegue desfasado. Los personales que Core no creó
(`result` distinto de `true` o `persona` nula) no se enriquecen con la propuesta ni se reenvían a
`create/preuniversitario`.

La lectura por documento (`GET /api/tesoreria/guarani/alumno/documento/{nroDocumento}` y los endpoints de
generación) primero intenta el match exacto y, si no hay coincidencias, vuelve a buscar comparando sólo la
parte numérica del documento guardado en Guarani, de modo que `1234567` encuentra a `AA1234567`. El reintento recorre `mdp_personas_documentos` sin índice, por eso sólo se ejecuta cuando el match exacto no devolvió filas.

### Diagrama de Secuencia — Endpoints Académicos y de Propuestas

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as REST Controller
    participant Service as Application Service
    participant UseCase as Use Case
    participant JPA as JPA Repository Adapter
    participant DB as PostgreSQL

    User->>REST: GET /api/tesoreria/guarani/ubicacion/tipo/{ubicacionTipo}
    REST->>Service: getByUbicacionTipo(ubicacionTipo)
    Service->>UseCase: getByUbicacionTipo(ubicacionTipo)
    UseCase->>JPA: findAllByUbicacionTipo(ubicacionTipo)
    JPA->>DB: SELECT locations by type
    DB-->>JPA: List of location entities
    JPA-->>REST: List of location responses
    REST-->>User: 200 OK

    User->>REST: GET /api/tesoreria/guarani/propuestaResponsableAcademica/responsableAcademica/{responsableAcademica}
    REST->>Service: getByResponsableAcademica(responsableAcademica)
    Service->>UseCase: find proposals by academic responsible
    UseCase->>JPA: findAllByResponsableAcademica(responsableAcademica)
    JPA->>DB: SELECT proposal relationships
    DB-->>JPA: Proposal relationship entities
    JPA-->>REST: Proposal relationship responses
    REST-->>User: 200 OK

    User->>REST: GET /api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}
    REST->>Service: getByUbicacion(ubicacion)
    Service->>UseCase: getByUbicacion(ubicacion)
    UseCase->>JPA: findAllByUbicacion(ubicacion)
    JPA->>DB: SELECT proposal offers by location
    DB-->>JPA: Proposal offer entities
    JPA-->>REST: Proposal offer responses
    REST-->>User: 200 OK

    User->>REST: GET /api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}/propuestaTipo/204
    REST->>Service: getByUbicacionPropuestaTipo204(ubicacion)
    Service->>UseCase: getByUbicacionAndPropuestaTipo(ubicacion, 204)
    UseCase->>JPA: findAllByUbicacionAndPropuestaTipo(ubicacion, 204)
    JPA->>DB: SELECT proposal offers by location and type
    DB-->>JPA: Proposal offer entities
    JPA-->>REST: Proposal offer responses
    REST-->>User: 200 OK
```

### Diagrama de Secuencia — Auditoría de Requests y Cambios

```mermaid
sequenceDiagram
    participant User as Usuario
    participant Filter as AuditRequestFilter
    participant App as Controllers / UseCases
    participant ORM as Hibernate
    participant Listener as AuditEntityListener
    participant Queue as AuditQueue
    participant Sender as AuditSender
    participant Audit as Servicio de Auditoría

    User->>Filter: request /api/tesoreria/guarani/...
    Filter->>Filter: arma contexto (X-Request-Id, X-User-Id, X-Usuario-Login, X-Forwarded-For)
    Filter->>App: doFilter(request, response)
    App-->>Filter: status y excepción (si hubo)
    opt Escritura de entidad
        App->>ORM: save / delete
        ORM->>Listener: post-insert / post-update / post-delete
        Listener->>Listener: arma diff con campos enmascarados
        Listener->>Queue: evento CHANGE en afterCommit
    end
    Filter->>Queue: evento REQUEST (ACCESS o INSERT/UPDATE/DELETE)
    Queue-->>Sender: drain(batch-size) cada sender-delay-ms
    Sender->>Audit: POST /api/tesoreria/auditoria/evento/lote (X-API-Key)
    Audit-->>Sender: 200 OK con eventos rechazados
    opt Error de transporte o 5xx
        Sender->>Queue: reencola hasta max-attempts
    end
```

### Diagrama de Secuencia — Cursadas por Alumno y Año Académico

```mermaid
sequenceDiagram
    participant User as Usuario
    participant REST as CursadaGuaraniController
    participant Service as CursadaGuaraniService
    participant UseCase as GetCursadasByNroDocumentoAndAnioAcademico UseCase
    participant GetUC as GetAlumnosByNroDocumento UseCase
    participant JPA as JpaCursadaGuaraniRepositoryAdapter
    participant DB as PostgreSQL

    User->>REST: GET /api/tesoreria/guarani/cursada/documento/{nroDocumento}/anioAcademico/{anioAcademico}
    REST->>Service: getAllByNroDocumentoAndAnioAcademico(nroDocumento, anioAcademico)
    Service->>UseCase: getByNroDocumentoAndAnioAcademico(nroDocumento, anioAcademico)
    UseCase->>GetUC: getByNroDocumento(nroDocumento)
    GetUC-->>UseCase: List~AlumnoGuarani~ (se descartan las personas sin alumno)
    alt Sin alumnos
        UseCase-->>REST: lista vacía
    else Con alumnos
        UseCase->>JPA: findAllByAlumnoInAndAnioAcademico(alumnos, anioAcademico)
        JPA->>DB: inscripciones en estado A del año académico, con comisión, actividad, período lectivo, período y período genérico
        DB-->>JPA: List~InscripcionCursadaGuaraniEntity~
        JPA->>DB: sga_elementos_plan por planVersion y elemento
        DB-->>JPA: List~ElementoPlanGuaraniEntity~
        JPA->>DB: nombres de sga_periodos_genericos de los períodos del plan
        DB-->>JPA: List~PeriodoGenericoGuaraniEntity~
        JPA->>DB: propuestas y sus responsables académicas
        DB-->>JPA: List~PropuestaGuaraniEntity~
        JPA->>JPA: anioPlan y período del plan por par exacto (planVersion y elemento). Sin período único en el plan usa el de la comisión. Responsable de menor id
        JPA-->>UseCase: List~CursadaGuarani~
        UseCase->>UseCase: una fila por (propuesta, planVersion, actividadCodigo, periodoLectivo) y orden estable
        UseCase-->>REST: List~CursadaGuarani~
    end
    REST->>REST: stream().map(mapper::toResponse)
    REST-->>User: 200 OK List~CursadaGuaraniResponse~ (nunca 404)
```

### Estructura del Proyecto

```mermaid
classDiagram
    class GuaraniApplication {
        +main(String[] args) void
    }

    class GuaraniConfiguration {
        <<Configuration>>
        <<EnableFeignClients>>
        <<EnableScheduling>>
    }

    class CursadaGuaraniController {
        <<RestController>>
        +getByNroDocumentoAndAnioAcademico(nroDocumento, anioAcademico) ResponseEntity
    }

    class MatriculadosController {
        <<RestController>>
        +search(MatriculadosRequest, Jwt) ResponseEntity
        +getLectivos() ResponseEntity
    }

    class ArancelInputController {
        <<RestController>>
        +input(ArancelInputRequest) ResponseEntity
    }

    class AlumnoGuaraniController {
        <<RestController>>
        +getAlumnoGuarani(alumno) ResponseEntity
        +getAlumnosByPropuestaTipo(propuestaTipo) ResponseEntity
        +getAlumnosByPropuestaTipoAndFechaLimite(propuestaTipo, fechaLimite) ResponseEntity
        +getAlumnosByNroDocumento(nroDocumento) ResponseEntity
        +createPersonalesByNroDocumento(nroDocumento) ResponseEntity
        +createPreuniversitarioByNroDocumento(nroDocumento) ResponseEntity
    }

    class PropuestaOfertaGuaraniController {
        <<RestController>>
        +getByUbicacion(ubicacion) ResponseEntity
        +getByUbicacionPropuestaTipo204(ubicacion) ResponseEntity
    }

    class PersonaGuaraniController {
        <<RestController>>
        +getPersonaGuarani(persona) ResponseEntity
    }

    class PersonaContactoGuaraniController {
        <<RestController>>
        +getPersonaContactoGuarani(personaContacto) ResponseEntity
    }

    class PersonaDocumentoGuaraniController {
        <<RestController>>
        +getPersonaDocumentoGuarani(documento) ResponseEntity
    }

    class PropuestaGuaraniController {
        <<RestController>>
        +getPropuestaGuarani(propuesta) ResponseEntity
        +getAllPropuestas() ResponseEntity
    }

    class PropuestaTipoGuaraniController {
        <<RestController>>
        +getPropuestaTipoGuarani(propuestaTipo) ResponseEntity
        +getAllPropuestaTipos() ResponseEntity
    }

    class TipoDocumentoGuaraniController {
        <<RestController>>
        +getTipoDocumentoGuarani(tipoDocumento) ResponseEntity
        +getAllTipoDocumentos() ResponseEntity
    }

    class UbicacionGuaraniController {
        <<RestController>>
        +getUbicacionGuarani(ubicacion) ResponseEntity
        +getAllUbicaciones() ResponseEntity
    }

    class RequisitoGuaraniController {
        <<RestController>>
        +getRequisitoGuarani(requisito) ResponseEntity
        +getAllRequisitos() ResponseEntity
        +getRequisitosByTipo(requisitoTipo) ResponseEntity
    }

    class RequisitoPresentadoGuaraniController {
        <<RestController>>
        +getRequisitoPresentadoGuarani(requisitoPresentado) ResponseEntity
        +getAllRequisitosPresentados() ResponseEntity
    }

    class RequisitoTipoGuaraniController {
        <<RestController>>
        +getRequisitoTipoGuarani(requisitoTipo) ResponseEntity
        +getAllRequisitoTipos() ResponseEntity
    }

    class PropuestaAspiraGuaraniController {
        <<RestController>>
        +getPropuestaAspiraGuarani(propuestaAspira) ResponseEntity
        +getByPropuestaUbicacionFechaInscripcionAndAnioAcademico(propuesta, ubicacion, fechaDesde, anioAcademico) ResponseEntity
    }

    class ResponsableAcademicaGuaraniController {
        <<RestController>>
        +getAllResponsablesAcademicas() ResponseEntity
    }

    class UbicacionTipoGuaraniController {
        <<RestController>>
        +getAllUbicacionTipos() ResponseEntity
    }

    class PropuestaResponsableAcademicaGuaraniController {
        <<RestController>>
        +getByResponsableAcademica(responsableAcademica) ResponseEntity
        +getByResponsableAcademicaAndPropuestaTipo(responsableAcademica) ResponseEntity
    }

    class AlumnoGuaraniService {
        <<Service>>
    }

    class PersonaGuaraniService {
        <<Service>>
    }

    class PersonaContactoGuaraniService {
        <<Service>>
    }

    class PersonaDocumentoGuaraniService {
        <<Service>>
    }

    class PropuestaGuaraniService {
        <<Service>>
    }

    class PropuestaTipoGuaraniService {
        <<Service>>
    }

    class TipoDocumentoGuaraniService {
        <<Service>>
    }

    class UbicacionGuaraniService {
        <<Service>>
    }

    class RequisitoGuaraniService {
        <<Service>>
    }

    class RequisitoPresentadoGuaraniService {
        <<Service>>
    }

    class RequisitoTipoGuaraniService {
        <<Service>>
    }

    class PropuestaAspiraGuaraniService {
        <<Service>>
    }

    class ResponsableAcademicaGuaraniService {
        <<Service>>
    }

    class UbicacionTipoGuaraniService {
        <<Service>>
    }

    class PropuestaResponsableAcademicaGuaraniService {
        <<Service>>
    }

    class PropuestaOfertaGuaraniService {
        <<Service>>
        +getByUbicacion(ubicacion) List~PropuestaOfertaGuarani~
        +getByUbicacionPropuestaTipo204(ubicacion) List~PropuestaOfertaGuarani~
    }

    class MatriculadosService {
        <<Service>>
        +getMatriculados(MatriculadosFiltro) MatriculadosResultado
        +getAniosLectivos() List~Integer~
    }

    class GuaraniMatriculadosAdapter {
        <<Component>>
        +findCarreras(responsableAcademicaId, propuestaTipo, propuesta) List~CarreraMatriculada~
        +findAlumnos(propuestas, ubicacionId, incluirPasivos) List~AlumnoMatriculado~
        +findMaterias(alumnos, anioAcademico) List~MateriaMatriculada~
    }

    class ArancelInputService {
        <<Service>>
        +getInput(ArancelInputRequest) ArancelInputResponse
    }

    class PlanGuaraniService {
        <<Service>>
        +getByPlanVersionIn(planVersions) List~PlanGuarani~
    }

    class SecurityConfig {
        <<Configuration>>
        +securityFilterChain(http) SecurityFilterChain
        +jwtDecoder(jwkSetUri, issuer) JwtDecoder
    }

    class PermisoEvaluator {
        <<Component>>
        +tiene(authentication, clave) boolean
    }

    class PermisosCacheService {
        <<Service>>
        +getPermisos(userId, token) Set~String~
    }

    class GuaraniScopeService {
        <<Service>>
        +puede(jwt, responsableAcademicaId, ubicacionId) boolean
    }

    class InternalTokenFilter {
        <<Filter>>
        +doFilterInternal(request, response, chain) void
    }

    class CoreCatalogsClient {
        <<Service>>
        +getUbicaciones() List~GuaraniUbicacionResponse~
    }

    class AlumnoGuaraniScheduler {
        <<Component>>
        +generatePreuniversitarios() void
    }

    class AlumnoGuaraniClient {
        <<FeignClient>>
        +createPreuniversitario(CreatePersonalesResponse) AlumnoGuarani
        +createPersonales(AlumnoGuarani) CreatePersonalesResponse
    }

    class CreatePersonalesResponse {
        <<DTO>>
        +Boolean result
        +AlumnoGuarani alumnoGuarani
        +PropuestaGuaraniResponse propuestaGuarani
        +PersonaCoreResponse persona
        +DomicilioCoreResponse domicilio
    }

    class PersonaCoreResponse {
        <<DTO>>
        +Integer uniqueId
        +Integer personaId
        +Integer documentoId
        +String apellido
        +String nombre
        +String sexo
        +String primero
        +String cuit
        +String cbu
        +String password
        +String hpum
    }

    class DomicilioCoreResponse {
        <<DTO>>
        +Integer domicilioId
        +Integer personaId
        +Integer documentoId
        +OffsetDateTime fecha
        +String calle
        +String puerta
        +String piso
        +String dpto
        +String telefono
        +String movil
        +String observaciones
        +String codigoPostal
        +Integer facultadId
        +Integer provinciaId
        +Integer localidadId
        +String emailPersonal
        +String emailInstitucional
        +String laboral
        +String emailPagador
    }

    class CreatePreuniversitarioByNroDocumentoUseCase {
        <<Interface>>
        +createPreuniversitarioByNroDocumento(String) List~AlumnoGuarani~
    }

    class CreatePersonalesByNroDocumentoUseCase {
        <<Interface>>
        +createPersonalesByNroDocumento(String) List~CreatePersonalesResponse~
    }

    class CreatePersonalesPort {
        <<Interface>>
        +createPersonales(AlumnoGuarani) CreatePersonalesResponse
    }

    class GetAlumnosByPropuestaTipoAndFechaInscripcionUseCase {
        <<Interface>>
        +getByPropuestaTipoAndFechaInscripcionAfter(Integer, LocalDate) List~AlumnoGuarani~
    }

    class GetAlumnosByNroDocumentoUseCase {
        <<Interface>>
        +getByNroDocumento(nroDocumento) List~AlumnoGuarani~
    }

    class GetUbicacionesByUbicacionTipoUseCase {
        <<Interface>>
        +getByUbicacionTipo(ubicacionTipo) List~UbicacionGuarani~
    }

    class Jsonifier {
        <<Utility>>
        +builder(T) Builder~T~
    }

    class AuditConfiguration {
        <<Configuration>>
        +auditRequestFilter(AuditProperties, AuditQueue, JwtDecoder) AuditRequestFilter
    }

    class AuditRequestFilter {
        <<Filter>>
        +doFilterInternal(request, response, chain) void
    }

    class AuditContext {
        <<Utility>>
        +correlationId() String
        +actorId() Long
        +actorType() String
        +incrementChanges() void
    }

    class AuditEventPublisher {
        <<Component>>
        +changePayload(entity, entityId, operation, diff, metadata) AuditEventPayload
        +publish(payload) void
        +publishScheduled(job, outcome, durationMs, error) void
    }

    class AuditQueue {
        <<Component>>
        +offer(payload) void
        +drain(max) List~QueuedEvent~
        +dropped() long
    }

    class AuditSender {
        <<Component>>
        +sendPending() void
    }

    class AuditProperties {
        <<ConfigurationProperties>>
        +Mode mode
        +String url
        +String apiKey
        +List~String~ maskFields
    }

    class AuditDiffBuilder {
        <<Component>>
        +build(persister, beforeState, afterState, operation) DiffResult
    }

    class AuditEntityListener {
        <<Component>>
        +onPostInsert(event) void
        +onPostUpdate(event) void
        +onPostDelete(event) void
    }

    class AuditEventListenerRegistrar {
        <<Component>>
        +register() void
    }

    class GuaraniApplicationTests {
        <<SpringBootTest>>
        +contextLoads() void
    }

    GuaraniApplication --> GuaraniConfiguration : uses
    AuditConfiguration --> AuditRequestFilter : creates
    AuditRequestFilter --> AuditContext : sets
    AuditRequestFilter --> AuditQueue : offers REQUEST
    AuditEntityListener --> AuditDiffBuilder : builds diff
    AuditEntityListener --> AuditEventPublisher : publishes CHANGE
    AuditEntityListener --> AuditContext : reads actor
    AuditEventListenerRegistrar --> AuditEntityListener : registers
    AuditEventPublisher --> AuditQueue : offers
    AuditSender --> AuditQueue : drains
    AuditSender --> AuditProperties : reads
    AuditDiffBuilder --> AuditProperties : masks
    AlumnoGuaraniScheduler --> AlumnoGuaraniService : schedules
    AlumnoGuaraniService --> GetAlumnosByPropuestaTipoAndFechaInscripcionUseCase : uses
    AlumnoGuaraniService --> CreatePreuniversitarioByNroDocumentoUseCase : uses
    AlumnoGuaraniService --> CreatePersonalesByNroDocumentoUseCase : uses
    CreatePreuniversitarioByNroDocumentoUseCase --> CreatePersonalesByNroDocumentoUseCase : delegates
    CreatePersonalesByNroDocumentoUseCase --> GetAlumnosByNroDocumentoUseCase : queries
    CreatePersonalesByNroDocumentoUseCase --> CreatePersonalesPort : delegates
    CreatePersonalesPort --> AlumnoGuaraniClient : calls
    AlumnoGuaraniController --> AlumnoGuaraniService : uses
    PersonaGuaraniController --> PersonaGuaraniService : uses
    PersonaContactoGuaraniController --> PersonaContactoGuaraniService : uses
    PersonaDocumentoGuaraniController --> PersonaDocumentoGuaraniService : uses
    PropuestaGuaraniController --> PropuestaGuaraniService : uses
    PropuestaTipoGuaraniController --> PropuestaTipoGuaraniService : uses
    PropuestaAspiraGuaraniController --> PropuestaAspiraGuaraniService : uses
    ResponsableAcademicaGuaraniController --> ResponsableAcademicaGuaraniService : uses
    UbicacionTipoGuaraniController --> UbicacionTipoGuaraniService : uses
    PropuestaResponsableAcademicaGuaraniController --> PropuestaResponsableAcademicaGuaraniService : uses
    PropuestaOfertaGuaraniController --> PropuestaOfertaGuaraniService : uses
    TipoDocumentoGuaraniController --> TipoDocumentoGuaraniService : uses
    UbicacionGuaraniController --> UbicacionGuaraniService : uses
    RequisitoGuaraniController --> RequisitoGuaraniService : uses
    RequisitoPresentadoGuaraniController --> RequisitoPresentadoGuaraniService : uses
    RequisitoTipoGuaraniController --> RequisitoTipoGuaraniService : uses
    UbicacionGuaraniService --> GetUbicacionesByUbicacionTipoUseCase : uses
    CursadaGuaraniController --> CursadaGuaraniService : uses
    MatriculadosController --> MatriculadosService : uses
    MatriculadosController --> GuaraniScopeService : valida alcance
    ArancelInputController --> ArancelInputService : uses
    ArancelInputService --> AlumnoGuaraniService : consulta alumno
    ArancelInputService --> CursadaGuaraniService : consulta cursadas y plan
    MatriculadosService --> GuaraniMatriculadosAdapter : compone
    GuaraniMatriculadosAdapter --> PlanGuaraniService : consulta planes
    SecurityConfig --> InternalTokenFilter : registra
    SecurityConfig --> PermisoEvaluator : habilita method security
    PermisoEvaluator --> PermisosCacheService : consulta
    GuaraniScopeService --> PermisosCacheService : consulta
    GuaraniScopeService --> CoreCatalogsClient : mapea sedes
    AuditConfiguration --> SecurityConfig : obtiene JwtDecoder
```

### Endpoints de la API

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/tesoreria/guarani/alumno/{id}` | Obtiene un alumno por ID |
| GET | `/api/tesoreria/guarani/alumno/propuestaTipo/{propuestaTipo}` | Obtiene alumnos por tipo de propuesta |
| GET | `/api/tesoreria/guarani/alumno/propuestaTipo/{propuestaTipo}/fechaLimite/{fechaLimite}` | Obtiene alumnos por tipo de propuesta y fecha límite de inscripción |
| GET | `/api/tesoreria/guarani/alumno/documento/{nroDocumento}` | Obtiene alumnos por número de documento; si el match exacto no devuelve nada, rebusca por la parte numérica |
| GET | `/api/tesoreria/guarani/alumno/generate/personales/create/{nroDocumento}` | Crea los personales asociados a los alumnos del documento y devuelve `List<CreatePersonalesResponse>` |
| GET | `/api/tesoreria/guarani/cursada/documento/{nroDocumento}/anioAcademico/{anioAcademico}` | Obtiene las cursadas vigentes del documento en el año académico (una fila por propuesta, plan, actividad y período lectivo) con `alumno`, comisión, período lectivo y fecha de inscripción; `200 []` si no hay coincidencias |
| POST | `/api/tesoreria/guarani/matriculados/search` | Devuelve los matriculados de facultad, sede y ciclo lectivo con estado, carrera/plan y materias; requiere el permiso `guarani.matriculados.consultar` y alcance sobre la facultad/sede |
| GET | `/api/tesoreria/guarani/matriculados/lectivos` | Devuelve los años lectivos disponibles para matrícula |
| POST | `/api/tesoreria/guarani/arancel/input` | Snapshot de sólo lectura para el cálculo de arancel de core: materias que cursa el alumno y todas las materias del plan, con año y período; sólo acepta `guarani.cursadas.servicio` |
| GET | `/api/tesoreria/guarani/persona/{id}` | Obtiene una persona por ID |
| GET | `/api/tesoreria/guarani/personaContacto/{id}` | Obtiene un contacto de persona por ID |
| GET | `/api/tesoreria/guarani/personaDocumento/{id}` | Obtiene un documento de persona por ID |
| GET | `/api/tesoreria/guarani/propuesta/` | Obtiene todas las propuestas |
| GET | `/api/tesoreria/guarani/propuesta/{id}` | Obtiene una propuesta por ID |
| GET | `/api/tesoreria/guarani/propuestaTipo/` | Obtiene todos los tipos de propuesta |
| GET | `/api/tesoreria/guarani/propuestaTipo/{id}` | Obtiene un tipo de propuesta por ID |
| GET | `/api/tesoreria/guarani/tipoDocumento/` | Obtiene todos los tipos de documento |
| GET | `/api/tesoreria/guarani/tipoDocumento/{id}` | Obtiene un tipo de documento por ID |
| GET | `/api/tesoreria/guarani/ubicacion/` | Obtiene todas las ubicaciones |
| GET | `/api/tesoreria/guarani/ubicacion/tipo/{ubicacionTipo}` | Obtiene ubicaciones por tipo |
| GET | `/api/tesoreria/guarani/ubicacion/{id}` | Obtiene una ubicación por ID |
| GET | `/api/tesoreria/guarani/ubicacionTipo/` | Obtiene todos los tipos de ubicación |
| GET | `/api/tesoreria/guarani/responsableAcademica/` | Obtiene todas las responsables académicas |
| GET | `/api/tesoreria/guarani/requisito/` | Obtiene todos los requisitos |
| GET | `/api/tesoreria/guarani/requisito/{id}` | Obtiene un requisito por ID |
| GET | `/api/tesoreria/guarani/requisito/tipo/{requisitoTipo}` | Obtiene requisitos por tipo |
| GET | `/api/tesoreria/guarani/requisitoPresentado/` | Obtiene todos los requisitos presentados |
| GET | `/api/tesoreria/guarani/requisitoPresentado/{id}` | Obtiene un requisito presentado por ID |
| GET | `/api/tesoreria/guarani/requisitoTipo/` | Obtiene todos los tipos de requisito |
| GET | `/api/tesoreria/guarani/requisitoTipo/{id}` | Obtiene un tipo de requisito por ID |
| GET | `/api/tesoreria/guarani/propuestaAspira/{id}` | Obtiene una propuesta aspira por ID |
| GET | `/api/tesoreria/guarani/propuestaAspira/propuesta/{propuesta}/ubicacion/{ubicacion}/fechaInscripcionDesde/{fechaDesde}/anio/academico/{anioAcademico}` | Filtra propuestas aspiras por propuesta, ubicación, fecha de inscripción desde y año académico |
| GET | `/api/tesoreria/guarani/propuestaResponsableAcademica/responsableAcademica/{responsableAcademica}` | Obtiene propuestas de una responsable académica |
| GET | `/api/tesoreria/guarani/propuestaResponsableAcademica/responsableAcademica/preuniversitario/{responsableAcademica}` | Obtiene propuestas preuniversitarias de una responsable académica |
| GET | `/api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}` | Obtiene ofertas de propuestas por ubicación |
| GET | `/api/tesoreria/guarani/propuestaOferta/ubicacion/{ubicacion}/propuestaTipo/204` | Obtiene ofertas de propuestas de tipo 204 por ubicación |
| GET | `/api/tesoreria/guarani/alumno/generate/preuniversitario/create/{nroDocumento}` | Crea preuniversitarios por número de documento a partir de los personales creados |

```
src/
├── main/
│   ├── java/um/tesoreria/guarani/
│   │   ├── GuaraniApplication.java
│   │   ├── configuration/
│   │   │   ├── GuaraniConfiguration.java
│   │   │   └── security/
│   │   │       ├── CoreCatalogsClient.java
│   │   │       ├── GuaraniScopeService.java
│   │   │       ├── InternalTokenFilter.java
│   │   │       ├── PermisoEfectivoResponse.java
│   │   │       ├── PermisoEvaluator.java
│   │   │       ├── PermisosCacheService.java
│   │   │       └── SecurityConfig.java
│   │   ├── audit/
│   │   │   ├── AuditConfiguration.java
│   │   │   ├── AuditContext.java
│   │   │   ├── AuditDiffBuilder.java
│   │   │   ├── AuditEntityListener.java
│   │   │   ├── AuditEventListenerRegistrar.java
│   │   │   ├── AuditEventPayload.java
│   │   │   ├── AuditEventPublisher.java
│   │   │   ├── AuditProperties.java
│   │   │   ├── AuditQueue.java
│   │   │   ├── AuditRequestFilter.java
│   │   │   └── AuditSender.java
│   │   ├── util/
│   │   │   ├── Jsonifier.java
│   │   │   └── Jsonifyable.java
│   │   └── hexagonal/guarani/
│   │       ├── alumnos/
│   │       │   ├── alumno/
│   │       │   │   ├── application/
│   │       │   │   │   ├── service/AlumnoGuaraniService.java
│   │       │   │   │   └── usecases/
│   │       │   │   │       ├── CreatePersonalesByNroDocumentoUseCaseImpl.java
│   │       │   │   │       ├── CreatePreuniversitarioByNroDocumentoUseCaseImpl.java
│   │       │   │   │       ├── GetAlumnoGuaraniUseCaseImpl.java
│   │       │   │   │       ├── GetAlumnosByNroDocumentoUseCaseImpl.java
│   │       │   │   │       ├── GetAlumnosByPropuestaTipoAndFechaInscripcionUseCaseImpl.java
│   │       │   │   │       └── GetAlumnosByPropuestaTipoUseCaseImpl.java
│   │       │   │   ├── domain/
│   │       │   │   │   ├── model/AlumnoGuarani.java
│   │       │   │   │   └── ports/
│   │       │   │   │       ├── in/
│   │       │   │   │       │   ├── CreatePersonalesByNroDocumentoUseCase.java
│   │       │   │   │       │   ├── CreatePreuniversitarioByNroDocumentoUseCase.java
│   │       │   │   │       │   ├── GetAlumnoGuaraniUseCase.java
│   │       │   │   │       │   ├── GetAlumnosByNroDocumentoUseCase.java
│   │       │   │   │       │   ├── GetAlumnosByPropuestaTipoAndFechaInscripcionUseCase.java
│   │       │   │   │       │   └── GetAlumnosByPropuestaTipoUseCase.java
│   │       │   │   │       └── out/AlumnoGuaraniRepository.java
│   │       │   │   └── infrastructure/
│   │       │   │       ├── client/
│   │       │   │       │   ├── AlumnoGuaraniClient.java
│   │       │   │       │   └── dto/
│   │       │   │       │       ├── CreatePersonalesResponse.java
│   │       │   │       │       ├── DomicilioCoreResponse.java
│   │       │   │       │       └── PersonaCoreResponse.java
│   │       │   │       ├── persistence/
│   │       │   │       │   ├── adapter/JpaAlumnoGuaraniRepositoryAdapter.java
│   │       │   │       │   ├── entity/AlumnoGuaraniEntity.java
│   │       │   │       │   ├── mapper/AlumnoGuaraniMapper.java
│   │       │   │       │   └── repository/
│   │       │   │       │       ├── JpaAlumnoGuaraniByFechaRepository.java
│   │       │   │       │       └── JpaAlumnoGuaraniRepository.java
│   │       │   │       ├── scheduler/AlumnoGuaraniScheduler.java
│   │       │   │       └── web/
│   │       │   │           ├── controller/AlumnoGuaraniController.java
│   │       │   │           ├── dto/AlumnoGuaraniResponse.java
│   │       │   │           └── mapper/AlumnoGuaraniDtoMapper.java
│   │       │   ├── persona/
│   │       │   ├── personaContacto/
│   │       │   └── personaDocumento/
│   │       ├── academicas/
│   │       │   ├── responsableAcademica/
│   │       │   ├── ubicacion/
│   │       │   └── ubicacionTipo/
│   │       ├── cursadas/
│   │       │   └── cursada/
│   │       ├── matriculados/
│   │       │   ├── application/
│   │       │   │   ├── exception/MatriculadosException.java
│   │       │   │   ├── service/MatriculadosService.java
│   │       │   │   └── usecases/
│   │       │   ├── domain/
│   │       │   │   ├── model/
│   │       │   │   └── ports/
│   │       │   └── infrastructure/
│   │       │       ├── client/adapter/GuaraniMatriculadosAdapter.java
│   │       │       └── web/
│   │       │           ├── controller/MatriculadosController.java
│   │       │           ├── dto/
│   │       │           └── mapper/MatriculadosDtoMapper.java
│   │       ├── arancel/
│   │       │   ├── application/service/ArancelInputService.java
│   │       │   └── infrastructure/web/
│   │       │       ├── controller/ArancelInputController.java
│   │       │       └── dto/
│   │       ├── propuestas/
│   │       │   ├── propuesta/
│   │       │   ├── propuestaTipo/
│   │       │   ├── propuestaAspira/
│   │       │   ├── propuestaOferta/
│   │       │   ├── propuestaResponsableAcademica/
│   │       │   └── plan/
│   │       ├── requisitos/
│   │       │   ├── requisito/
│   │       │   ├── requisitoPresentado/
│   │       │   └── requisitoTipo/
│   └── resources/
│       ├── bootstrap.yml
│       └── banner.txt
└── test/
    ├── java/um/tesoreria/guarani/
    │   ├── GuaraniApplicationTests.java
    │   ├── audit/
    │   │   ├── AuditDiffBuilderTest.java
    │   │   ├── AuditQueueTest.java
    │   │   └── AuditRequestFilterTest.java
    │   └── hexagonal/guarani/
    │       ├── arancel/
    │       │   ├── application/service/ArancelInputServiceTest.java
    │       │   └── infrastructure/web/controller/ArancelInputControllerTest.java
    │       └── matriculados/
    │           ├── MatriculadoPostgresDevIT.java
    │           ├── application/usecases/GetMatriculadosUseCaseImplTest.java
    │           └── infrastructure/web/controller/MatriculadosControllerTest.java
    └── resources/
        └── application.yml
```

## Tecnologías

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 25 | Lenguaje de programación |
| Spring Boot | 4.2.0 | Framework principal |
| Spring Cloud | 2026.0.0 | Microservicios |
| Spring Security | - | Autenticación JWT y autorización por permiso |
| OAuth2 Resource Server | - | Validación del JWT RS256 contra el JWKS de core |
| Spring Data JPA | - | Persistencia ORM |
| PostgreSQL | - | Base de datos relacional |
| Consul Discovery | - | Service discovery |
| OpenFeign | - | Clientes HTTP declarativos |
| Caffeine | - | Caché en memoria |
| Auditoría | - | Filtro HTTP + listeners Hibernate con cola en memoria |
| SpringDoc OpenAPI | 3.3.0 | Documentación de APIs |
| Lombok | - | Reducción de boilerplate |
| Maven | 3+ | Build tool |

## Requisitos

- **Java 25** (JDK)
- **Maven 3.x** (o usar el wrapper `./mvnw`)
- **PostgreSQL** (base de datos, esquema `negocio`)
- **Consul** (para service discovery)
- **Tesoreria Core Service** (JWKS, permisos efectivos y catálogos de sedes; además del procesamiento y la creación de personales/preuniversitarios)
- **Servicio de Auditoría** (para el envío de eventos cuando `TESORERIA_AUDIT_MODE=SEND`; opcional en `OFF`/`LOG`)
- **Docker** (opcional, para contenedor)

## Inicio Rápido

### Compilar

```bash
./mvnw clean package
```

### Ejecutar

```bash
./mvnw spring-boot:run
```

### Docker

```bash
docker build -t um-tesoreria-guarani .
docker run -p 8080:8080 um-tesoreria-guarani
```

## Configuración

Las propiedades se definen en `bootstrap.yml` y pueden sobrescribirse por variable de entorno:

| Variable | Por Defecto | Descripción |
|---|---|---|
| `APP_PORT` | `8080` | Puerto del servidor |
| `APP_LOGGING` | `debug` | Nivel de log |
| `APP_SERVER` | `server` | Host de PostgreSQL |
| `APP_DATABASE` | `database` | Nombre de la base de datos |
| `APP_USERNAME` | `username` | Usuario de PostgreSQL |
| `APP_PASSWORD` | `password` | Contraseña de PostgreSQL |
| `APP_TESTING` | `false` | Desactiva el scheduler programado para entornos de prueba |
| `APP_JWT_JWK_SET_URI` | `http://tesoreria-core-service:8092/api/tesoreria/core/auth/jwks` | JWKS de core con el que se validan los JWT |
| `APP_INTERNAL_TOKEN` | `dev-internal-token` | Token de servicio que core envía en `X-Internal-Token` |
| `APP_CORE_BASE_URL` | `http://tesoreria-core-service:8092/api/tesoreria/core` | Base URL de core para permisos efectivos y catálogos de sedes |

El servicio se registra en Consul con:
- **Nombre:** `tesoreria-guarani-service`
- **Tags:** `tesoreria`, `guarani`
- **Health check:** `/actuator/health/readiness`; si el chequeo queda en estado crítico durante 5 minutos, el registro se poda (deregistra)
- **Resolución de instancias:** `query-passing: true`, por lo que Feign/LoadBalancer solo resuelven instancias de otros servicios cuyos checks están en estado `passing`

### Seguridad

El módulo Guaraní es un resource server OAuth2: valida el JWT RS256 contra el JWKS de core (`APP_JWT_JWK_SET_URI`) y exige identidad en todos los endpoints bajo `/api/tesoreria/guarani/**`. Ningún endpoint de la API queda público; sólo `/actuator/health`.

- **JWT de usuario:** el `sub` debe ser el `userId` numérico; los roles llegan en el claim `roles` (se convierten a `ROLE_*`). El claim `login` se usa para la auditoría y los claims `responsableAcademicaId` y `geograficaId` para el alcance por facultad y sede.
- **Permisos:** se resuelven con `GET /permisoEfectivo/usuario/{userId}` de core, se cachean 2 minutos y se evalúan con `@PreAuthorize` a través de `@permisoEvaluator`. Si core no responde, se deniega (fail-closed). Claves usadas: `guarani.catalogos.consultar`, `guarani.datos_personales.consultar`, `guarani.pendientes.consultar`, `guarani.pendientes.crear`, `guarani.beneficios.consultar`, `guarani.cursadas.consultar` y `guarani.matriculados.consultar`. La administración de claves, roles y overrides vive en `tesoreria-core-service`.
- **Alcance:** `GuaraniScopeService` valida que la facultad solicitada coincida con el claim `responsableAcademicaId` y que la sede pertenezca al `geograficaId` del usuario (mapeo Guaraní ↔ Tesium en core). El permiso `guarani.alcance.global` desactiva el acotamiento.
- **Llamado interno core → Guaraní:** `cursada` y `arancel` aceptan el header `X-Internal-Token` con el valor de `APP_INTERNAL_TOKEN`; se autentica como servicio con la autoridad `guarani.cursadas.servicio`. No reemplaza al JWT de usuario: si hay Bearer válido, ese tiene prioridad.

### Auditoría

La auditoría se envía al servicio de auditoría configurado en `TESORERIA_AUDIT_URL` (por defecto `http://localhost:8211`) y se configura con:

| Variable | Por Defecto | Descripción |
|---|---|---|
| `TESORERIA_AUDIT_MODE` | `SEND` | `OFF` no captura, `LOG` captura y loguea, `SEND` encola y envía por HTTP |
| `TESORERIA_AUDIT_REQUEST_EVENTS` | `true` | Emite el evento `REQUEST` al terminar cada request auditado |
| `TESORERIA_AUDIT_ACCESS_EVENTS` | `true` | Audita también las lecturas (`GET`) |
| `TESORERIA_AUDIT_CHANGE_EVENTS` | `true` | Emite `CHANGE` por escritura de entidad vía listeners de Hibernate |
| `TESORERIA_AUDIT_URL` | `http://localhost:8211` | Base URL del servicio de auditoría |
| `TESORERIA_AUDIT_API_KEY` | *(vacío)* | API key enviada en el header `X-API-Key` |
| `TESORERIA_AUDIT_QUEUE_CAPACITY` | `2000` | Tope de la cola en memoria; al llenarse se descartan eventos y se cuenta `dropped` |
| `TESORERIA_AUDIT_BATCH_SIZE` | `200` | Eventos por lote |
| `TESORERIA_AUDIT_MAX_ATTEMPTS` | `10` | Reintentos antes de descartar un evento |
| `TESORERIA_AUDIT_SENDER_DELAY_MS` | `2000` | Intervalo entre envíos |
| `TESORERIA_AUDIT_SENDER_INITIAL_DELAY_MS` | `5000` | Espera inicial antes del primer envío |
| `TESORERIA_AUDIT_MAX_PAYLOAD_CHARS` | `32768` | Payload máximo del diff antes de descartarlo y marcar `truncated` |
| `TESORERIA_AUDIT_MASK_FIELDS` | `password,clave,autenticacion,token,tokenAlta,email,emailTemporal,cbu,cuenta,documento,nroDocumento,telefono,telefonoCodigoArea,telefonoNumero,celular` | Campos enmascarados en el diff |
| `TESORERIA_AUDIT_INCLUDE_PREFIXES` | `/api/tesoreria/guarani` | Prefijos de path que se auditan |

- **Qué se audita:** requests bajo los prefijos incluidos — `GET` con `access-events` activo y métodos mutantes con `request-events` activo — y escrituras de entidades. Se excluyen `/actuator`, `/error`, `/swagger-ui` y `/v3/api-docs`.
- **Identidad:** el actor se toma del `sub` numérico y del claim `login` del JWT; si no hay JWT válido se usan `X-User-Id` (o el legacy `X-Usuario-Id`) y `X-Usuario-Login`, y sin esos headers el evento queda como `ANONYMOUS` con `actor_trust=CLIENT`. La correlación usa `X-Request-Id` (se genera si falta) y la IP sale de `X-Forwarded-For` o del socket.
- **Entrega:** `POST {url}/api/tesoreria/auditoria/evento/lote` con `X-API-Key`. Los errores de transporte y los `5xx` se reintentan hasta `max-attempts`; los lotes con `400`/`401`/`403`/`422` se descartan y se loguean. Si `url` o `api-key` están vacíos no se envía nada y los eventos permanecen en la cola.
- **Límites:** la cola es en memoria (sin outbox); si el proceso termina con eventos pendientes, se pierden. Los tests fijan `tesoreria.audit.mode=OFF` en `src/test/resources/application.yml`.

## API

La documentación interactiva de la API está disponible en:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Actuator:** `http://localhost:8080/actuator`

Salvo `/actuator/health`, la API y Swagger UI requieren `Authorization: Bearer <JWT>` emitido por core. Las llamadas internas de core pueden usar `X-Internal-Token` en `cursada` y `arancel`.

## Licencia

Este proyecto está licenciado bajo la **GNU Affero General Public License v3.0** (AGPL-3.0). Ver el archivo [LICENSE](LICENSE) para más detalles.
