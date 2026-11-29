package repositorio;

public class RepositorioException extends Exception {
    public RepositorioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public RepositorioException(String mensaje) {
        super(mensaje);
    }
}