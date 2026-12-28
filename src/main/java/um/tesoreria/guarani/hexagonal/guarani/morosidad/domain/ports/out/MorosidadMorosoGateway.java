package um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadMoroso;

import java.time.LocalDate;
import java.util.List;

public interface MorosidadMorosoGateway {
    List<MorosidadMoroso> findByAlumno(Integer alumno);

    MorosidadMoroso create(Integer alumno, Integer nroTransaccion, LocalDate fecha);

    void delete(Integer idMoroso);
}
