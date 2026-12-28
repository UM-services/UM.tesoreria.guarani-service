package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;

import java.util.List;

public interface GetMorososGuaraniByAlumnoUseCase {

    List<MorosoGuarani> getByAlumno(Integer alumno);
}
