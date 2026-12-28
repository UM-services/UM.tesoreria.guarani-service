package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;

import java.util.List;

public interface CreatePersonalesByNroDocumentoUseCase {

    List<CreatePersonalesResult> createPersonalesByNroDocumento(String nroDocumento);
}
