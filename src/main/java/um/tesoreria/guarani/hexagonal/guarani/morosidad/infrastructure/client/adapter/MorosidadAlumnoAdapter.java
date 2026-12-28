package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.FindAlumnoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadAlumnoGateway;

@Component
@RequiredArgsConstructor
public class MorosidadAlumnoAdapter implements MorosidadAlumnoGateway {

    private final FindAlumnoGuaraniUseCase findAlumnoGuaraniUseCase;

    @Override
    public boolean existsAlumno(Integer alumno) {
        return findAlumnoGuaraniUseCase.findByAlumnoId(alumno).isPresent();
    }
}
