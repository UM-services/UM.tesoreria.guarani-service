package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception;

public class MorosoExtGuaraniException extends RuntimeException {

    public MorosoExtGuaraniException(Integer idMorosoExt, Short tipoDeuda) {
        super("Could not find morosoExt with idMorosoExt: " + idMorosoExt + " and tipoDeuda: " + tipoDeuda);
    }

    public MorosoExtGuaraniException(String message) {
        super(message);
    }
}
