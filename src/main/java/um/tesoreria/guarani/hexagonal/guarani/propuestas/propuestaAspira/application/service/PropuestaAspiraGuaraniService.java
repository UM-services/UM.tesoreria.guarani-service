package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspirasByPropuestaUbicacionAndFechaInscripcionUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspiraGuaraniUseCase;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PropuestaAspiraGuaraniService {

    private final GetPropuestaAspiraGuaraniUseCase getPropuestaAspiraGuaraniUseCase;
    private final GetPropuestaAspirasByPropuestaUbicacionAndFechaInscripcionUseCase getPropuestaAspirasByPropuestaUbicacionAndFechaInscripcionUseCase;
    private final GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase getPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase;

    public PropuestaAspiraGuarani getByPropuestaAspiraId(Integer propuestaAspiraId) {
        return getPropuestaAspiraGuaraniUseCase.getByPropuestaAspiraId(propuestaAspiraId);
    }

    public List<PropuestaAspiraGuarani> getByPropuestaUbicacionFechaInscripcionAndAnioAcademico(
            Integer propuesta, Integer ubicacion, LocalDate fechaDesde, Integer anioAcademico) {
        return getPropuestaAspirasByPropuestaUbicacionAndFechaInscripcionUseCase
                .getByPropuestaUbicacionFechaInscripcionAndAnioAcademico(propuesta, ubicacion, fechaDesde, anioAcademico);
    }

    public List<PropuestaAspiraGuarani> getByAnioAcademicoAndPropuestaIn(
            Integer anioAcademico, Collection<Integer> propuestas) {
        return getPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase
                .getByAnioAcademicoAndPropuestaIn(anioAcademico, propuestas);
    }
}
