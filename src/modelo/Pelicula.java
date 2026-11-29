package modelo;
import java.util.ArrayList;

// Subclase Pelicula que extiende de ContenidoAudiovisual
public class Pelicula extends ContenidoAudiovisual {
    private String estudio;
    private ArrayList<Actor> actores = new ArrayList<>();

    public Pelicula(int id, String titulo, int duracionEnMinutos, String genero, String estudio) {
        super(id, titulo, duracionEnMinutos, genero);
        this.estudio = estudio;
    }
    
    public Pelicula(String titulo, int duracionEnMinutos, String genero, String estudio) {
        super(titulo, duracionEnMinutos, genero);
        this.estudio = estudio;
    }

    public String getEstudio() {
        return estudio;
    }

    public void setEstudio(String estudio) {
        this.estudio = estudio;
    }
    public void agregarActor(Actor actor) {
        actores.add(actor);
    }

    public void quitarActor(Actor actor) {
        actores.remove(actor);
    }

    public ArrayList<Actor> getActores() {
        return new ArrayList<>(actores);
    }
    
    @Override
    protected String getNombreTipo() { return "pelicula"; }

    @Override
    protected String detallesEspecificos() {
        return "Estudio: " + estudio + "\n"
                + listaComoTexto("Reparto:", actores, "(sin actores registrados)");
    }
}