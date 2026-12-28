package um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.model.ResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in.FindResponsableAcademicaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.out.ResponsableAcademicaGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindResponsableAcademicaGuaraniUseCaseImpl implements FindResponsableAcademicaGuaraniUseCase {

    private final ResponsableAcademicaGuaraniRepository repository;

    @Override
    public Optional<ResponsableAcademicaGuarani> findByResponsableAcademica(Integer responsableAcademica) {
        return repository.findByResponsableAcademica(responsableAcademica);
    }
}
