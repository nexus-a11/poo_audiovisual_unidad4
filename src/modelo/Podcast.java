//Clase Podcast
package modelo;

import java.util.ArrayList;

// Subclase Podcast que extiende de ContenidoAudiovisual
public class Podcast extends ContenidoAudiovisual {
    private String anfitrion;
    private String plataforma;
    private ArrayList<Invitado> invitados = new ArrayList<>(); // AGREGACIÓN

    public Podcast(int id, String titulo, int duracionEnMinutos, String genero, String anfitrion, String plataforma) {
    	super(id, titulo, duracionEnMinutos, genero);
    	this.anfitrion = anfitrion;
    	this.plataforma = plataforma;
	}
    
    public Podcast(String titulo, int duracionEnMinutos, String genero, String anfitrion, String plataforma) {
    super(titulo, duracionEnMinutos, genero);
	this.anfitrion = anfitrion;
	this.plataforma = plataforma;
    }

    public String getAnfitrion() {
        return anfitrion;
    }

    public void setAnfitrion(String anfitrion) {
        this.anfitrion = anfitrion;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public void agregarInvitado(Invitado invitado) {
        invitados.add(invitado);
    }

    public void quitarInvitado(Invitado invitado) {
        invitados.remove(invitado);
    }

    public ArrayList<Invitado> getInvitados() {
        return new ArrayList<>(invitados);
    }

    @Override
    protected String getNombreTipo() { return "podcast"; }

    @Override
    protected String detallesEspecificos() {
        return "Anfitrion: " + anfitrion + "\n"
                + "Plataforma: " + plataforma + "\n"
                + listaComoTexto("Invitados:", invitados, "(sin invitados registrados)");
    }
}