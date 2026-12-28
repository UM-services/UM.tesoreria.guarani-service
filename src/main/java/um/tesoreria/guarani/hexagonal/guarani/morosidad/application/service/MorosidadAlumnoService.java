package um.tesoreria.guarani.hexagonal.guarani.morosidad.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.in.ApplyMorosidadAlumnoUseCase;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class MorosidadAlumnoService {

    private final ApplyMorosidadAlumnoUseCase applyMorosidadAlumnoUseCase;

    public MorosidadAlumnoEstado apply(Integer alumno, Boolean moroso, Integer nroTransaccion, BigDecimal deuda) {
        return applyMorosidadAlumnoUseCase.apply(alumno, moroso, nroTransaccion, deuda);
    }
}
