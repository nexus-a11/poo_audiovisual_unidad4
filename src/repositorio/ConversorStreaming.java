package repositorio;

import modelo.ContenidoAudiovisual;
import modelo.Streaming;

public class ConversorStreaming implements ConversorContenido {

    @Override
    public String getTipo() { return "STREAMING"; }

    @Override
    public boolean soporta(ContenidoAudiovisual contenido) { return contenido instanceof Streaming; }

    @Override
    public ContenidoAudiovisual crear(String[] fila) {
        return new Streaming(Integer.parseInt(fila[1].trim()), fila[2],
                Integer.parseInt(fila[3].trim()), fila[4], fila[5], fila[6],
                Integer.parseInt(fila[7].trim()));
    }

    @Override
    public void escribir(ContenidoAudiovisual contenido, SalidaCsv salida) {
        Streaming streaming = (Streaming) contenido;
        salida.agregarContenido(getTipo(), streaming, streaming.getStreamer(),
                streaming.getPlataforma(), streaming.getEspectadores());
    }
}
