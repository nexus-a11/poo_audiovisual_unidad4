package repositorio;

import modelo.ContenidoAudiovisual;
import modelo.Invitado;
import modelo.Podcast;

public class ConversorPodcast implements ConversorContenido {

    @Override
    public String getTipo() { return "PODCAST"; }

    @Override
    public boolean soporta(ContenidoAudiovisual contenido) { return contenido instanceof Podcast; }

    @Override
    public ContenidoAudiovisual crear(String[] fila) {
        return new Podcast(Integer.parseInt(fila[1].trim()), fila[2],
                Integer.parseInt(fila[3].trim()), fila[4], fila[5], fila[6]);
    }

    @Override
    public void escribir(ContenidoAudiovisual contenido, SalidaCsv salida) {
        Podcast podcast = (Podcast) contenido;
        salida.agregarContenido(getTipo(), podcast, podcast.getAnfitrion(), podcast.getPlataforma(), "");
        for (Invitado invitado : podcast.getInvitados()) {
            salida.agregarInvitado(podcast.getId(), invitado);
        }
    }
}
