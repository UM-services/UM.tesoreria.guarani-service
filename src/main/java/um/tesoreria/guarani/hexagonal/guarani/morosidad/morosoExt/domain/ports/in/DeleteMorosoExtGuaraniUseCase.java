package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in;

public interface DeleteMorosoExtGuaraniUseCase {

    void delete(Integer idMorosoExt, Short tipoDeuda);
}
