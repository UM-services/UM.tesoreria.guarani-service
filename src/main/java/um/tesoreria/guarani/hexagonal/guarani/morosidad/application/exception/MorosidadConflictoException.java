package um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception;

public class MorosidadConflictoException extends RuntimeException {
    public MorosidadConflictoException(String message) {
        super(message);
    }
}
