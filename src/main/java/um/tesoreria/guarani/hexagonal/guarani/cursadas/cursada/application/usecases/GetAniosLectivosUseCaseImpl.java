package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetAniosLectivosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.out.CursadaGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAniosLectivosUseCaseImpl implements GetAniosLectivosUseCase {

    private final CursadaGuaraniRepository repository;

    @Override
    public List<Integer> getAniosLectivos() {
        return repository.findAniosLectivos();
    }
}
