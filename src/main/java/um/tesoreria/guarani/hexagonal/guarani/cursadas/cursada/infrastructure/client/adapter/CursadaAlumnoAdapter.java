package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.out.CursadaAlumnoGateway;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CursadaAlumnoAdapter implements CursadaAlumnoGateway {

    private final GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;

    @Override
    public List<Integer> findAlumnoIdsByNroDocumento(String nroDocumento) {
        List<Integer> alumnos = new ArrayList<>();
        for (var alumno : getAlumnosByNroDocumentoUseCase.getByNroDocumento(nroDocumento)) {
            if (alumno.getAlumno() != null) {
                alumnos.add(alumno.getAlumno());
            }
        }
        return alumnos;
    }
}
