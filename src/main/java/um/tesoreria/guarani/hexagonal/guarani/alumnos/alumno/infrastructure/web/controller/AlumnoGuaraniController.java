package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.exception.AlumnoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.service.AlumnoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter.CreatePersonalesResponseMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.CreatePersonalesResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.mapper.AlumnoGuaraniDtoMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/guarani/alumno")
@RequiredArgsConstructor
@Slf4j
public class AlumnoGuaraniController {

    private final AlumnoGuaraniService service;
    private final AlumnoGuaraniDtoMapper mapper;
    private final CreatePersonalesResponseMapper createPersonalesResponseMapper;

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.datos_personales.consultar')")
    @GetMapping("/{alumno}")
    public ResponseEntity<AlumnoGuaraniResponse> getAlumnoGuarani(@PathVariable Integer alumno) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.getByAlumnoId(alumno)));
        } catch (AlumnoGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.datos_personales.consultar')")
    @GetMapping("/propuestaTipo/{propuestaTipo}")
    public ResponseEntity<List<AlumnoGuaraniResponse>> getAlumnosByPropuestaTipo(@PathVariable Integer propuestaTipo) {
        return ResponseEntity.ok(service.getAllByPropuestaTipo(propuestaTipo).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.datos_personales.consultar')")
    @GetMapping("/propuestaTipo/{propuestaTipo}/fechaLimite/{fechaLimite}")
    public ResponseEntity<List<AlumnoGuaraniResponse>> getAlumnosByPropuestaTipoAndFechaLimite(
            @PathVariable Integer propuestaTipo, @PathVariable LocalDate fechaLimite) {
        return ResponseEntity.ok(service.getAllByPropuestaTipoAndFechaLimite(propuestaTipo, fechaLimite).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.datos_personales.consultar')")
    @GetMapping("/documento/{nroDocumento}")
    public ResponseEntity<List<AlumnoGuaraniResponse>> getAlumnosByNroDocumento(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.getAllByNroDocumento(nroDocumento).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.pendientes.crear')")
    @GetMapping("/generate/personales/create/{nroDocumento}")
    public ResponseEntity<List<CreatePersonalesResponse>> createPersonalesByNroDocumento(@PathVariable String nroDocumento) {
        log.debug("GET AlumnoGuaraniController.createPersonalesByNroDocumento for {}", nroDocumento);
        return ResponseEntity.ok(service.createPersonalesByNroDocumento(nroDocumento).stream()
                .map(createPersonalesResponseMapper::toResponse)
                .toList());
    }

    @PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.pendientes.crear')")
    @GetMapping("/generate/preuniversitario/create/{nroDocumento}")
    public ResponseEntity<List<AlumnoGuaraniResponse>> createPreuniversitarioByNroDocumento(@PathVariable String nroDocumento) {
        log.debug("POST AlumnoGuaraniController.createPreuniversitarioByNroDocumento for {}", nroDocumento);
        return ResponseEntity.ok(service.createPreuniversitarioByNroDocumento(nroDocumento).stream()
                .map(mapper::toResponse)
                .toList());
    }

}
