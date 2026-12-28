package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.FindAlumnoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindAlumnoGuaraniUseCaseImpl implements FindAlumnoGuaraniUseCase {

    private final AlumnoGuaraniRepository repository;

    @Override
    public Optional<AlumnoGuarani> findByAlumnoId(Integer alumnoId) {
        return repository.findByAlumnoId(alumnoId);
    }
}
