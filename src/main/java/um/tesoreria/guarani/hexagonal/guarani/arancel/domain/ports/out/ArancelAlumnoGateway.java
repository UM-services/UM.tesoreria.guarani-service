package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelAlumno;

import java.util.List;

public interface ArancelAlumnoGateway {
    List<ArancelAlumno> findByDocumento(String documento);
}
