package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadAlumnoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.service.MorosidadAlumnoService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto.MorosidadAlumnoRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto.MorosidadAlumnoResponse;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.mapper.MorosidadAlumnoDtoMapper;

@RestController
@RequestMapping("/api/tesoreria/guarani/morosidad")
@RequiredArgsConstructor
public class MorosidadAlumnoController {

    private final MorosidadAlumnoService service;
    private final MorosidadAlumnoDtoMapper mapper;

    @PutMapping("/{alumno}")
    @PreAuthorize("hasAuthority('guarani.cursadas.servicio') or @permisoEvaluator.tiene(authentication, 'guarani.morosidad.administrar')")
    public ResponseEntity<MorosidadAlumnoResponse> apply(@PathVariable Integer alumno,
                                                          @Valid @RequestBody MorosidadAlumnoRequest request) {
        try {
            MorosidadAlumnoResponse response = mapper.toResponse(service.apply(
                    alumno, request.getMoroso(), request.getNroTransaccion(), request.getDeuda()));
            return ResponseEntity.ok(response);
        } catch (MorosidadAlumnoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (MorosidadConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de morosidad inválidos");
        }
    }
}
