package um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;

import java.math.BigDecimal;

public interface ApplyMorosidadAlumnoUseCase {

    MorosidadAlumnoEstado apply(Integer alumno, Boolean moroso, Integer nroTransaccion, BigDecimal deuda);
}
