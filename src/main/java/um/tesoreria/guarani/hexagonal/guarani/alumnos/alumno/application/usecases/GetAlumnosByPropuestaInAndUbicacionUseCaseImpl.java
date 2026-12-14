package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByPropuestaInAndUbicacionUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAlumnosByPropuestaInAndUbicacionUseCaseImpl
        implements GetAlumnosByPropuestaInAndUbicacionUseCase {

    private final AlumnoGuaraniRepository repository;

    @Override
    public List<AlumnoGuarani> getByPropuestaInAndUbicacion(Collection<Integer> propuestas, Integer ubicacion) {
        return repository.findAllByPropuestaInAndUbicacion(propuestas, ubicacion);
    }
}
