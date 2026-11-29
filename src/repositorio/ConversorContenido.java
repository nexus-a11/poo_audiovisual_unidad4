package repositorio;

import modelo.ContenidoAudiovisual;

/**
 * Sabe convertir UN tipo de contenido desde y hacia el CSV.
 * Para soportar un tipo nuevo se crea otra implementación; CsvRepository no cambia.
 */
public interface ConversorContenido {

    /** Valor de la columna "tipo" en contenidos.csv (ej. PELICULA). */
    String getTipo();

    boolean soporta(ContenidoAudiovisual contenido);

    /**
     * Crea el contenido a partir de una fila de contenidos.csv.
     * Columnas: 0 tipo, 1 id, 2 titulo, 3 duracion, 4 genero, 5-7 extras.
     * Puede lanzar NumberFormatException si un número es inválido.
     */
    ContenidoAudiovisual crear(String[] fila);

    /** Agrega las filas de este contenido (y de sus datos asociados) a la salida. */
    void escribir(ContenidoAudiovisual contenido, SalidaCsv salida);
}
