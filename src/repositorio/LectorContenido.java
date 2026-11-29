package repositorio;

import java.util.List;
import modelo.ContenidoAudiovisual;

public interface LectorContenido {
    List<ContenidoAudiovisual> cargar() throws RepositorioException;
}
