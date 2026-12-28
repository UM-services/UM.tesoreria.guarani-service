package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.service.MorosoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto.MorosoGuaraniRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto.MorosoGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.mapper.MorosoGuaraniDtoMapper;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/guarani/moroso")
@RequiredArgsConstructor
@PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.morosidad.consultar') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar') or hasAuthority('guarani.cursadas.servicio')")
public class MorosoGuaraniController {

    private final MorosoGuaraniService service;
    private final MorosoGuaraniDtoMapper mapper;

    @GetMapping("/")
    public ResponseEntity<List<MorosoGuaraniResponse>> getAllMorosos() {
        return ResponseEntity.ok(service.getAll().stream()
                .map(mapper::toResponse)
                .toList());
    }

    @GetMapping("/alumno/{alumno}")
    public ResponseEntity<List<MorosoGuaraniResponse>> getMorososByAlumno(@PathVariable Integer alumno) {
        return ResponseEntity.ok(service.getByAlumno(alumno).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @GetMapping("/transaccion/{nroTransaccion}")
    public ResponseEntity<MorosoGuaraniResponse> getMorosoByNroTransaccion(@PathVariable Integer nroTransaccion) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.getByNroTransaccion(nroTransaccion)));
        } catch (MorosoGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/{idMoroso}")
    public ResponseEntity<MorosoGuaraniResponse> getMoroso(@PathVariable Integer idMoroso) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.getById(idMoroso)));
        } catch (MorosoGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<MorosoGuaraniResponse> createMoroso(@Valid @RequestBody MorosoGuaraniRequest request) {
        try {
            MorosoGuaraniResponse response = mapper.toResponse(service.create(mapper.toDomain(request)));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (MorosoGuaraniConflictException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alumno inexistente o datos duplicados");
        }
    }

    @PutMapping("/{idMoroso}")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<MorosoGuaraniResponse> updateMoroso(@PathVariable Integer idMoroso,
                                                               @Valid @RequestBody MorosoGuaraniRequest request) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.update(idMoroso, mapper.toDomain(request))));
        } catch (MorosoGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (MorosoGuaraniConflictException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alumno inexistente o datos duplicados");
        }
    }

    @DeleteMapping("/{idMoroso}")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<Void> deleteMoroso(@PathVariable Integer idMoroso) {
        try {
            service.delete(idMoroso);
            return ResponseEntity.noContent().build();
        } catch (MorosoGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
