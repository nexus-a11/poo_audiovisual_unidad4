package modelo;

import java.util.ArrayList;

// Subclase SerieDeTV que extiende de ContenidoAudiovisual
public class SerieDeTV extends ContenidoAudiovisual {
    private ArrayList<Temporada> temporadas = new ArrayList<>(); // COMPOSICIÓN

    public SerieDeTV(int id, String titulo, int duracionEnMinutos, String genero) {
        super(id, titulo, duracionEnMinutos, genero);
    }
    
    public SerieDeTV(String titulo, int duracionEnMinutos, String genero) {
        super(titulo, duracionEnMinutos, genero);
    }

    public void agregarTemporada(int numero, int cantidadCapitulos) {
        temporadas.add(new Temporada(numero, cantidadCapitulos));
    }

    public ArrayList<Temporada> getTemporadas() {
        return new ArrayList<>(temporadas);
    }

    public int getCantidadTemporadas() {
        return temporadas.size();
    }

    @Override
    protected String getNombreTipo() { return "serie de TV"; }

    @Override
    protected String detallesEspecificos() {
        return listaComoTexto("Temporadas: " + temporadas.size(), temporadas,
                "(sin temporadas registradas)");
    }
}