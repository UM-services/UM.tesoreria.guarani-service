package um.tesoreria.guarani.hexagonal.guarani.morosidad.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadAlumnoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadDeuda;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadMoroso;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.in.ApplyMorosidadAlumnoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadAlumnoGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadExtensionGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadMorosoGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplyMorosidadAlumnoUseCaseImpl implements ApplyMorosidadAlumnoUseCase {

    public static final Short TIPO_DEUDA_TESORERIA = 1;
    public static final Short TIPO_DEUDA_PREEXISTENTE = 2;

    private final MorosidadMorosoGateway morosoGateway;
    private final MorosidadExtensionGateway extensionGateway;
    private final MorosidadAlumnoGateway alumnoGateway;

    @Override
    @Transactional
    public MorosidadAlumnoEstado apply(Integer alumno, Boolean moroso, Integer nroTransaccion, BigDecimal deuda) {
        if (alumno == null || moroso == null) {
            throw new MorosidadAlumnoException("alumno y moroso son obligatorios");
        }
        validarAlumno(alumno);

        List<MorosidadMoroso> cabeceras = morosoGateway.findByAlumno(alumno);
        MorosidadMoroso cabecera = cabeceras.isEmpty() ? null : cabeceras.getFirst();
        if (cabeceras.size() > 1) {
            log.warn("Morosidad Guaraní: alumno {} tiene {} cabeceras moroso; se usa idMoroso {}",
                    alumno, cabeceras.size(), cabecera.getIdMoroso());
        }

        if (Boolean.TRUE.equals(moroso)) {
            return registrarMorosidad(alumno, cabecera, nroTransaccion, deuda);
        }
        return quitarMorosidad(alumno, cabecera);
    }

    private MorosidadAlumnoEstado registrarMorosidad(Integer alumno, MorosidadMoroso cabecera,
                                                      Integer nroTransaccion, BigDecimal deuda) {
        if (deuda == null) {
            throw new MorosidadAlumnoException("deuda es obligatorio cuando moroso=true");
        }
        if (cabecera == null) {
            if (nroTransaccion == null) {
                throw new MorosidadAlumnoException("nroTransaccion es obligatorio al crear la cabecera de moroso");
            }
            cabecera = morosoGateway.create(alumno, nroTransaccion, LocalDate.now());
        }

        List<MorosidadExtension> extensiones = extensionGateway.findByIdMoroso(cabecera.getIdMoroso());
        boolean tieneTesoreria = extensiones.stream()
                .anyMatch(ext -> TIPO_DEUDA_TESORERIA.equals(ext.getTipoDeuda()));
        if (tieneTesoreria) {
            extensionGateway.update(cabecera.getIdMoroso(), TIPO_DEUDA_TESORERIA, deuda);
        } else {
            extensionGateway.create(cabecera.getIdMoroso(), TIPO_DEUDA_TESORERIA, deuda);
        }

        List<MorosidadExtension> actuales = extensionGateway.findByIdMoroso(cabecera.getIdMoroso());
        return estado(alumno, true, cabecera, actuales);
    }

    private MorosidadAlumnoEstado quitarMorosidad(Integer alumno, MorosidadMoroso cabecera) {
        if (cabecera == null) {
            return estado(alumno, false, null, List.of());
        }

        List<MorosidadExtension> extensiones = extensionGateway.findByIdMoroso(cabecera.getIdMoroso());
        boolean tieneTesoreria = extensiones.stream()
                .anyMatch(ext -> TIPO_DEUDA_TESORERIA.equals(ext.getTipoDeuda()));
        if (tieneTesoreria) {
            extensionGateway.delete(cabecera.getIdMoroso(), TIPO_DEUDA_TESORERIA);
        }

        boolean tienePreexistente = extensiones.stream()
                .anyMatch(ext -> TIPO_DEUDA_PREEXISTENTE.equals(ext.getTipoDeuda()));
        if (!tienePreexistente) {
            morosoGateway.delete(cabecera.getIdMoroso());
            return estado(alumno, false, null, List.of());
        }

        List<MorosidadExtension> restantes = extensiones.stream()
                .filter(ext -> !TIPO_DEUDA_TESORERIA.equals(ext.getTipoDeuda()))
                .toList();
        return estado(alumno, true, cabecera, restantes);
    }

    private void validarAlumno(Integer alumno) {
        if (!alumnoGateway.existsAlumno(alumno)) {
            throw new MorosidadAlumnoException("No existe el alumno: " + alumno);
        }
    }

    private MorosidadAlumnoEstado estado(Integer alumno, boolean moroso, MorosidadMoroso cabecera,
                                          List<MorosidadExtension> extensiones) {
        return MorosidadAlumnoEstado.builder()
                .alumno(alumno)
                .moroso(moroso)
                .idMoroso(cabecera == null ? null : cabecera.getIdMoroso())
                .fecha(cabecera == null ? null : cabecera.getFecha())
                .tiposDeuda(extensiones.stream()
                        .map(ext -> MorosidadDeuda.builder()
                                .tipoDeuda(ext.getTipoDeuda())
                                .deuda(ext.getDeuda())
                                .build())
                        .toList())
                .build();
    }
}
