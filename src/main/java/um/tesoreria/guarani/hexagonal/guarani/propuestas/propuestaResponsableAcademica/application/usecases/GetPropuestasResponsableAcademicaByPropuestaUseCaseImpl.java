package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.in.GetPropuestasResponsableAcademicaByPropuestaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.out.PropuestaResponsableAcademicaGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPropuestasResponsableAcademicaByPropuestaUseCaseImpl
        implements GetPropuestasResponsableAcademicaByPropuestaUseCase {

    private final PropuestaResponsableAcademicaGuaraniRepository repository;

    @Override
    public List<PropuestaResponsableAcademicaGuarani> getByPropuesta(Integer propuesta) {
        return repository.findAllByPropuesta(propuesta);
    }
}
