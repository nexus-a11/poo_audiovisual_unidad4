package repositorio;

import java.util.List;
import modelo.ContenidoAudiovisual;

public interface EscritorContenido {
    void guardar(List<ContenidoAudiovisual> contenidos) throws RepositorioException;
}
