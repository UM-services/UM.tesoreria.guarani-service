package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.service.MorosoExtGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto.MorosoExtGuaraniCreateRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto.MorosoExtGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto.MorosoExtGuaraniUpdateRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.mapper.MorosoExtGuaraniDtoMapper;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/guarani/morosoExt")
@RequiredArgsConstructor
@PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.morosidad.consultar') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar') or hasAuthority('guarani.cursadas.servicio')")
public class MorosoExtGuaraniController {

    private final MorosoExtGuaraniService service;
    private final MorosoExtGuaraniDtoMapper mapper;

    @GetMapping("/")
    public ResponseEntity<List<MorosoExtGuaraniResponse>> getAllMorososExt() {
        return ResponseEntity.ok(service.getAll().stream()
                .map(mapper::toResponse)
                .toList());
    }

    @GetMapping("/moroso/{idMorosoExt}")
    public ResponseEntity<List<MorosoExtGuaraniResponse>> getMorososExtByIdMoroso(
            @PathVariable Integer idMorosoExt) {
        return ResponseEntity.ok(service.getByIdMoroso(idMorosoExt).stream()
                .map(mapper::toResponse)
                .toList());
    }

    @GetMapping("/{idMorosoExt}/{tipoDeuda}")
    public ResponseEntity<MorosoExtGuaraniResponse> getMorosoExt(@PathVariable Integer idMorosoExt,
                                                                  @PathVariable Short tipoDeuda) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.getById(idMorosoExt, tipoDeuda)));
        } catch (MorosoExtGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<MorosoExtGuaraniResponse> createMorosoExt(
            @Valid @RequestBody MorosoExtGuaraniCreateRequest request) {
        try {
            MorosoExtGuaraniResponse response = mapper.toResponse(service.create(mapper.toDomain(request)));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (MorosoExtGuaraniConflictException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de morosoExt inválidos");
        }
    }

    @PutMapping("/{idMorosoExt}/{tipoDeuda}")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<MorosoExtGuaraniResponse> updateMorosoExt(
            @PathVariable Integer idMorosoExt,
            @PathVariable Short tipoDeuda,
            @RequestBody MorosoExtGuaraniUpdateRequest request) {
        try {
            return ResponseEntity.ok(mapper.toResponse(
                    service.update(idMorosoExt, tipoDeuda, request.getDeuda())));
        } catch (MorosoExtGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de morosoExt inválidos");
        }
    }

    @DeleteMapping("/{idMorosoExt}/{tipoDeuda}")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<Void> deleteMorosoExt(@PathVariable Integer idMorosoExt,
                                                @PathVariable Short tipoDeuda) {
        try {
            service.delete(idMorosoExt, tipoDeuda);
            return ResponseEntity.noContent().build();
        } catch (MorosoExtGuaraniException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
