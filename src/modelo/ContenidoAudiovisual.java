package modelo;
import java.util.List;

public abstract class ContenidoAudiovisual {
    private static int contar = 0;
    private String titulo;
    private int duracionEnMinutos;
    private String genero;
    private int id;

    public ContenidoAudiovisual(String titulo, int duracionEnMinutos, String genero) {
        this(contar++, titulo, duracionEnMinutos, genero);
    }

    protected ContenidoAudiovisual(int id, String titulo, int duracionEnMinutos, String genero) {
        this.id = id;
        this.titulo = validarTexto(titulo, "El titulo");
        this.duracionEnMinutos = validarDuracion(duracionEnMinutos);
        this.genero = validarTexto(genero, "El genero");
        contar = Math.max(contar, id + 1);
    }
    

    // Getter y Setter para el campo 'titulo'
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = validarTexto(titulo, "El titulo");
    }

    // Getter y Setter para el campo 'duracionEnMinutos'
    public int getDuracionEnMinutos() {
        return duracionEnMinutos;
    }

    public void setDuracionEnMinutos(int duracionEnMinutos) {
        this.duracionEnMinutos = validarDuracion(duracionEnMinutos);
    }

    // Getter y Setter para el campo 'genero'
    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = validarTexto(genero, "El genero");
    }

    // Getter para el campo 'id' (no se proporciona el Setter ya que 'id' se asigna en el constructor y parece ser inmutable)
    public int getId() {
        return id;
    }
    
    private static String validarTexto(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacio");
        }
        return valor.trim();
    }

    private static int validarDuracion(int minutos) {
        if (minutos <= 0) {
            throw new IllegalArgumentException("La duracion debe ser mayor que 0");
        }
        return minutos;
    }
    
    public String obtenerDetalles() {
        StringBuilder detalles = new StringBuilder();
        detalles.append("=== ").append(getNombreTipo().toUpperCase()).append(" ===\n");
        detalles.append("ID: ").append(id).append("\n");
        detalles.append("Titulo: ").append(titulo).append("\n");
        detalles.append("Duracion en minutos: ").append(duracionEnMinutos).append("\n");
        detalles.append("Genero: ").append(genero).append("\n");
        detalles.append(detallesEspecificos());
        return detalles.toString();
    }

    protected abstract String getNombreTipo();

    protected abstract String detallesEspecificos();

    protected String listaComoTexto(String encabezado, List<?> elementos, String mensajeVacio) {
        StringBuilder texto = new StringBuilder(encabezado).append("\n");
        if (elementos.isEmpty()) {
            return texto.append(" ").append(mensajeVacio).append("\n").toString();
        }
        for (Object elemento : elementos) {
            texto.append(" - ").append(elemento).append("\n");
        }
        return texto.toString();
    }
}