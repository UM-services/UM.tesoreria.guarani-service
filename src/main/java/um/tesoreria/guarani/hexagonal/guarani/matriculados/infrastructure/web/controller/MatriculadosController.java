package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.exception.MatriculadosException;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.service.MatriculadosService;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto.LectivoResponse;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto.MatriculadosRequest;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto.MatriculadosResponse;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.mapper.MatriculadosDtoMapper;
import um.tesoreria.guarani.configuration.security.GuaraniScopeService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/guarani/matriculados")
@RequiredArgsConstructor
@PreAuthorize("@permisoEvaluator.tiene(authentication, 'guarani.matriculados.consultar')")
public class MatriculadosController {

    private final MatriculadosService service;
    private final MatriculadosDtoMapper mapper;
    private final GuaraniScopeService scopeService;

    @PostMapping("/search")
    public ResponseEntity<MatriculadosResponse> search(@Valid @RequestBody MatriculadosRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        boolean permitido;
        try {
            permitido = scopeService.puede(jwt, request.getResponsableAcademicaId(), request.getUbicacionId());
        } catch (RuntimeException e) {
            permitido = false;
        }
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Sin alcance para la facultad o sede solicitada");
        }
        try {
            return ResponseEntity.ok(mapper.toResponse(service.getMatriculados(mapper.toDomain(request))));
        } catch (MatriculadosException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/lectivos")
    public ResponseEntity<List<LectivoResponse>> getLectivos() {
        return ResponseEntity.ok(service.getAniosLectivos().stream()
                .map(mapper::toLectivoResponse)
                .toList());
    }
}
