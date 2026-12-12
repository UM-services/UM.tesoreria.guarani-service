package um.tesoreria.guarani.hexagonal.guarani.matriculados.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in.GetLectivosMatriculadosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out.MatriculadosDataPort;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLectivosMatriculadosUseCaseImpl implements GetLectivosMatriculadosUseCase {

    private final MatriculadosDataPort port;

    @Override
    public List<Integer> getAniosLectivos() {
        return port.findAniosLectivos();
    }
}
