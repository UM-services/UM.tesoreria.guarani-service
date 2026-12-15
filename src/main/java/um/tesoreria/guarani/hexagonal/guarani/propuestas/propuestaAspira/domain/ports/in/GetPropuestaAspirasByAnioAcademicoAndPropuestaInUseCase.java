package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;

import java.util.Collection;
import java.util.List;

public interface GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase {
    List<PropuestaAspiraGuarani> getByAnioAcademicoAndPropuestaIn(Integer anioAcademico, Collection<Integer> propuestas);
}
