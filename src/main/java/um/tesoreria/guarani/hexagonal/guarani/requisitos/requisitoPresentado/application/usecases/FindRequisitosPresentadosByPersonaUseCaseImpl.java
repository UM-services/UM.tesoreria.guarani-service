package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.ports.in.FindRequisitosPresentadosByPersonaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.ports.out.RequisitoPresentadoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindRequisitosPresentadosByPersonaUseCaseImpl implements FindRequisitosPresentadosByPersonaUseCase {

    private final RequisitoPresentadoRepository repository;

    @Override
    public List<RequisitoPresentadoGuarani> findByPersona(Integer persona) {
        return repository.findAllByPersona(persona);
    }
}
