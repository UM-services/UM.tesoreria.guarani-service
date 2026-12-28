package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.entity.PropuestaResponsableAcademicaGuaraniEntity;

@Component
public class PropuestaResponsableAcademicaGuaraniMapper {

    public PropuestaResponsableAcademicaGuarani toDomain(PropuestaResponsableAcademicaGuaraniEntity entity) {
        if (entity == null) {
            return null;
        }
        return PropuestaResponsableAcademicaGuarani.builder()
                .propuesta(entity.getPropuesta())
                .responsableAcademica(entity.getResponsableAcademica())
                .informaAraucanoCodigoUa(entity.getInformaAraucanoCodigoUa())
                .build();
    }
}
