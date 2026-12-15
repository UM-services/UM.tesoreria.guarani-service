package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in;

import java.util.List;

public interface GetLectivosMatriculadosUseCase {
    List<Integer> getAniosLectivos();
}
