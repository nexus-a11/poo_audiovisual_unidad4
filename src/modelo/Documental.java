package modelo;

// Subclase Documental que extiende de ContenidoAudiovisual
public class Documental extends ContenidoAudiovisual {
    private String tema;
    private Investigador investigador; // ASOCIACION

    public Documental(int id, String titulo, int duracionEnMinutos, String genero, String tema) {
        super(id, titulo, duracionEnMinutos, genero);
        this.tema = tema;
    }
    
    public Documental(String titulo, int duracionEnMinutos, String genero, String tema) {
        super(titulo, duracionEnMinutos, genero);
        this.tema = tema;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }
    public Investigador getInvestigador() {
        return investigador;
    }

    public void setInvestigador(Investigador investigador) {
        this.investigador = investigador;
    }
    
    @Override
    protected String getNombreTipo() { return "documental"; }

    @Override
    protected String detallesEspecificos() {
        String textoInvestigador = (investigador == null)
                ? "(sin investigador asignado)" : investigador.toString();
        return "Tema: " + tema + "\n"
                + "Investigador: " + textoInvestigador + "\n";
    }
}