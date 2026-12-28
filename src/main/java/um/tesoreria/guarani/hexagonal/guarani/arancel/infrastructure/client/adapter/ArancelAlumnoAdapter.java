package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelAlumno;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelAlumnoGateway;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ArancelAlumnoAdapter implements ArancelAlumnoGateway {

    private final GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;

    @Override
    public List<ArancelAlumno> findByDocumento(String documento) {
        List<ArancelAlumno> alumnos = new ArrayList<>();
        for (var alumno : getAlumnosByNroDocumentoUseCase.getByNroDocumento(documento)) {
            alumnos.add(ArancelAlumno.builder()
                    .alumno(alumno.getAlumno())
                    .persona(alumno.getPersona())
                    .planVersion(alumno.getPlanVersion())
                    .ubicacion(alumno.getUbicacion())
                    .build());
        }
        return alumnos;
    }
}
