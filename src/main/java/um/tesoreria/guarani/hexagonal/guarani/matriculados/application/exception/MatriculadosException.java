package um.tesoreria.guarani.hexagonal.guarani.matriculados.application.exception;

public class MatriculadosException extends RuntimeException {
    public MatriculadosException() {
        super("No se pudieron obtener los matriculados");
    }

    public MatriculadosException(String message) {
        super(message);
    }
}
