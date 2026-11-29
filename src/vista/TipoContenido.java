package vista;

public enum TipoContenido {
    PELICULA(1, "Pelicula"),
    SERIE(2, "Serie de TV"),
    DOCUMENTAL(3, "Documental"),
    PODCAST(4, "Podcast"),
    STREAMING(5, "Streaming");

    private final int numero;
    private final String descripcion;

    TipoContenido(int numero, String descripcion) {
        this.numero = numero;
        this.descripcion = descripcion;
    }

    public int getNumero() { return numero; }

    public String getDescripcion() { return descripcion; }

    /** Devuelve el tipo con ese número, o null si no existe. */
    public static TipoContenido desdeNumero(int numero) {
        for (TipoContenido tipo : values()) {
            if (tipo.numero == numero) {
                return tipo;
            }
        }
        return null;
    }
}
