package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.out.PropuestaAspiraGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCaseImpl
        implements GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase {

    private final PropuestaAspiraGuaraniRepository repository;

    @Override
    public List<PropuestaAspiraGuarani> getByAnioAcademicoAndPropuestaIn(
            Integer anioAcademico, Collection<Integer> propuestas) {
        return repository.findAllByAnioAcademicoAndPropuestaIn(anioAcademico, propuestas);
    }
}
