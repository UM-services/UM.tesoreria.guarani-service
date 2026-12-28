package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception;

public class MorosoGuaraniException extends RuntimeException {

    public MorosoGuaraniException(Integer idMoroso) {
        super("Could not find moroso with id: " + idMoroso);
    }

    public MorosoGuaraniException(String message) {
        super(message);
    }
}
