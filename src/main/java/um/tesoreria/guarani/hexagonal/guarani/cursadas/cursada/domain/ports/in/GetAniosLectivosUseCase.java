package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in;

import java.util.List;

public interface GetAniosLectivosUseCase {
    List<Integer> getAniosLectivos();
}
