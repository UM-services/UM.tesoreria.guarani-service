package um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.model.ResponsableAcademicaGuarani;

import java.util.Optional;

public interface FindResponsableAcademicaGuaraniUseCase {

    Optional<ResponsableAcademicaGuarani> findByResponsableAcademica(Integer responsableAcademica);
}
