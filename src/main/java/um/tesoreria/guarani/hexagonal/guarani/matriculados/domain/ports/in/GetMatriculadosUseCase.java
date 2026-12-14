package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MatriculadosFiltro;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MatriculadosResultado;

public interface GetMatriculadosUseCase {
    MatriculadosResultado getMatriculados(MatriculadosFiltro filtro);
}
