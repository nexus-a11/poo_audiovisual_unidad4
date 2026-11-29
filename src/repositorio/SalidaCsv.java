package repositorio;

import java.util.ArrayList;
import java.util.List;

import modelo.Actor;
import modelo.ContenidoAudiovisual;
import modelo.Investigador;
import modelo.Invitado;
import modelo.Temporada;

/** Acumula las filas CSV de cada archivo y conoce el formato de cada fila. */
class SalidaCsv {

    static final String SEPARADOR = ";";

    private final List<String> contenidos = new ArrayList<>();
    private final List<String> actores = new ArrayList<>();
    private final List<String> temporadas = new ArrayList<>();
    private final List<String> investigadores = new ArrayList<>();
    private final List<String> invitados = new ArrayList<>();

    void agregarContenido(String tipo, ContenidoAudiovisual contenido,
                          Object extra1, Object extra2, Object extra3) {
        contenidos.add(unirCampos(tipo, contenido.getId(), contenido.getTitulo(),
                contenido.getDuracionEnMinutos(), contenido.getGenero(), extra1, extra2, extra3));
    }

    void agregarActor(int idPelicula, Actor actor) {
        actores.add(unirCampos(idPelicula, actor.getNombre(), actor.getEdad(), actor.getPais()));
    }

    void agregarTemporada(int idSerie, Temporada temporada) {
        temporadas.add(unirCampos(idSerie, temporada.getNumero(), temporada.getNumCapitulos()));
    }

    void agregarInvestigador(int idDocumental, Investigador investigador) {
        investigadores.add(unirCampos(idDocumental, investigador.getNombre(),
                investigador.getEspecialidad(), investigador.getAniosExperiencia()));
    }

    void agregarInvitado(int idPodcast, Invitado invitado) {
        invitados.add(unirCampos(idPodcast, invitado.getNombre(), invitado.getProfesion()));
    }

    List<String> getContenidos() { return contenidos; }
    List<String> getActores() { return actores; }
    List<String> getTemporadas() { return temporadas; }
    List<String> getInvestigadores() { return investigadores; }
    List<String> getInvitados() { return invitados; }

    private static String unirCampos(Object... campos) {
        StringBuilder fila = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                fila.append(SEPARADOR);
            }
            fila.append(limpiar(String.valueOf(campos[i])));
        }
        return fila.toString();
    }

    /** Evita que el texto rompa el formato del CSV. */
    private static String limpiar(String texto) {
        return texto.replace(SEPARADOR, ",").replace("\r", " ").replace("\n", " ");
    }
}
