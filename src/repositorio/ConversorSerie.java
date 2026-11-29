package repositorio;

import modelo.ContenidoAudiovisual;
import modelo.SerieDeTV;
import modelo.Temporada;

public class ConversorSerie implements ConversorContenido {

    @Override
    public String getTipo() { return "SERIE"; }

    @Override
    public boolean soporta(ContenidoAudiovisual contenido) { return contenido instanceof SerieDeTV; }

    @Override
    public ContenidoAudiovisual crear(String[] fila) {
        return new SerieDeTV(Integer.parseInt(fila[1].trim()), fila[2],
                Integer.parseInt(fila[3].trim()), fila[4]);
    }

    @Override
    public void escribir(ContenidoAudiovisual contenido, SalidaCsv salida) {
        SerieDeTV serie = (SerieDeTV) contenido;
        salida.agregarContenido(getTipo(), serie, "", "", "");
        for (Temporada temporada : serie.getTemporadas()) {
            salida.agregarTemporada(serie.getId(), temporada);
        }
    }
}
