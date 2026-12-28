package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraResumen;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PropuestaAspiraGuaraniRepository {
    Optional<PropuestaAspiraGuarani> findByPropuestaAspiraId(Integer propuestaAspiraId);

    List<PropuestaAspiraGuarani> findAllByPropuestaAndUbicacionAndFechaInscripcionFromAndAnioAcademico(
            Integer propuesta, Integer ubicacion, LocalDate fechaDesde, Integer anioAcademico);

    List<PropuestaAspiraGuarani> findAllByAnioAcademicoAndPropuestaIn(Integer anioAcademico, Collection<Integer> propuestas);

    List<PropuestaAspiraResumen> findAllResumenByPropuestaIn(Collection<Integer> propuestas);
}
