package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.guarani.hexagonal.guarani.arancel.application.service.ArancelInputService;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputRequest;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputResponse;

/**
 * Endpoint interno de sólo lectura para el cálculo de arancel de core.
 * No expone el cálculo: devuelve el snapshot de materias y plan.
 */
@RestController
@RequestMapping("/api/tesoreria/guarani/arancel")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('guarani.cursadas.servicio')")
public class ArancelInputController {

    private final ArancelInputService service;

    @PostMapping("/input")
    public ResponseEntity<ArancelInputResponse> input(@Valid @RequestBody ArancelInputRequest request) {
        return ResponseEntity.ok(service.getInput(request));
    }
}
