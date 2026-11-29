//Clase Streaming

package modelo;

// Subclase Streaming que extiende de ContenidoAudiovisual
public class Streaming extends ContenidoAudiovisual {
    private String streamer;
    private String plataforma;
    private int espectadores;

    public Streaming(int id, String titulo, int duracionEnMinutos, String genero, String streamer, String plataforma, int espectadores) {
    	super(id, titulo, duracionEnMinutos, genero);
    	this.streamer = streamer;
    	this.plataforma = plataforma;
    	this.espectadores = espectadores;
    }
    
    public Streaming(String titulo, int duracionEnMinutos, String genero, String streamer, String plataforma, int espectadores) {
    super(titulo, duracionEnMinutos, genero);
	this.streamer = streamer;
	this.plataforma = plataforma;
	this.espectadores = espectadores;
}

    public String getStreamer() {
        return streamer;
    }

    public void setStreamer(String streamer) {
        this.streamer = streamer;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public int getEspectadores() {
        return espectadores;
    }

    public void setEspectadores(int espectadores) {
        this.espectadores = espectadores;
    }

    public void sumarEspectadores(int cantidad) {
        espectadores += cantidad;
    }

    @Override
    protected String getNombreTipo() { return "streaming"; }

    @Override
    protected String detallesEspecificos() {
        return "Streamer: " + streamer + "\n"
                + "Plataforma: " + plataforma + "\n"
                + "Espectadores: " + espectadores + "\n";
    }
}