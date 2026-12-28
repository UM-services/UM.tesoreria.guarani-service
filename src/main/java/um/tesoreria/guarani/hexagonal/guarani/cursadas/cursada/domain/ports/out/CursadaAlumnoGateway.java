package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.out;

import java.util.List;

public interface CursadaAlumnoGateway {
    List<Integer> findAlumnoIdsByNroDocumento(String nroDocumento);
}
