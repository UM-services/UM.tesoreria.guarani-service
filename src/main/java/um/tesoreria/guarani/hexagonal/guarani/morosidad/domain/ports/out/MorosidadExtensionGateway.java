package um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadExtension;

import java.math.BigDecimal;
import java.util.List;

public interface MorosidadExtensionGateway {
    List<MorosidadExtension> findByIdMoroso(Integer idMoroso);

    void create(Integer idMoroso, Short tipoDeuda, BigDecimal deuda);

    void update(Integer idMoroso, Short tipoDeuda, BigDecimal deuda);

    void delete(Integer idMoroso, Short tipoDeuda);
}
