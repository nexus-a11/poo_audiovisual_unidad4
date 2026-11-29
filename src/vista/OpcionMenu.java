package vista;

public enum OpcionMenu {
    LISTAR(1, "Listar contenidos"),
    BUSCAR(2, "Buscar por titulo"),
    AGREGAR(3, "Agregar contenido"),
    ELIMINAR(4, "Eliminar contenido"),
    GUARDAR(5, "Guardar en archivos"),
    SALIR(0, "Salir");

    private final int numero;
    private final String descripcion;

    OpcionMenu(int numero, String descripcion) {
        this.numero = numero;
        this.descripcion = descripcion;
    }

    public int getNumero() { return numero; }

    public String getDescripcion() { return descripcion; }

    /** Devuelve la opción con ese número, o null si no existe. */
    public static OpcionMenu desdeNumero(int numero) {
        for (OpcionMenu opcion : values()) {
            if (opcion.numero == numero) {
                return opcion;
            }
        }
        return null;
    }
}
