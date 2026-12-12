package um.tesoreria.guarani.hexagonal.guarani.matriculados.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MatriculadosFiltro;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MatriculadosResultado;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in.GetLectivosMatriculadosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in.GetMatriculadosUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatriculadosService {

    private final GetMatriculadosUseCase getMatriculadosUseCase;
    private final GetLectivosMatriculadosUseCase getLectivosMatriculadosUseCase;

    public MatriculadosResultado getMatriculados(MatriculadosFiltro filtro) {
        return getMatriculadosUseCase.getMatriculados(filtro);
    }

    public List<Integer> getAniosLectivos() {
        return getLectivosMatriculadosUseCase.getAniosLectivos();
    }
}
