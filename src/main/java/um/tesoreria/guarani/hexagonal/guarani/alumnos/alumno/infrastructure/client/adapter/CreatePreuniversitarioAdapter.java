package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.CreatePreuniversitarioPort;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.AlumnoGuaraniClient;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CreatePreuniversitarioAdapter implements CreatePreuniversitarioPort {

    private final AlumnoGuaraniClient alumnoGuaraniClient;
    private final CreatePersonalesResponseMapper responseMapper;

    @Override
    public Optional<AlumnoGuarani> createPreuniversitario(CreatePersonalesResult personales) {
        return Optional.ofNullable(alumnoGuaraniClient.createPreuniversitario(responseMapper.toResponse(personales)));
    }
}
