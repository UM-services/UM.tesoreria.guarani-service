package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;

import java.time.LocalDate;

public interface CreateMorosoGuaraniUseCase {

    MorosoGuarani create(MorosoGuarani moroso);

    default MorosoGuarani create(Integer alumno, Integer nroTransaccion, LocalDate fecha) {
        return create(MorosoGuarani.builder()
                .alumno(alumno)
                .nroTransaccion(nroTransaccion)
                .fecha(fecha)
                .build());
    }
}
