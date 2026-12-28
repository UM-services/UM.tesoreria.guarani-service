package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception;

public class MorosoExtGuaraniConflictException extends RuntimeException {

    public MorosoExtGuaraniConflictException(Integer idMorosoExt, Short tipoDeuda) {
        super("Ya existe morosoExt con idMorosoExt: " + idMorosoExt + " y tipoDeuda: " + tipoDeuda);
    }
}
