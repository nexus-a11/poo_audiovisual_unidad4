package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PodcastTest {

    private final Podcast podcast = new Podcast("El Pabellon", 127, "Terror", "Carlos Mena", "Spotify");

    @Test
    void empiezaSinInvitados() {
        assertTrue(podcast.getInvitados().isEmpty());
        assertTrue(podcast.obtenerDetalles().contains("(sin invitados registrados)"));
    }

    @Test
    void agregaYQuitaInvitados() {
        Invitado invitado = new Invitado("Tomas Delgado", "Comediante");

        podcast.agregarInvitado(invitado);
        assertEquals(1, podcast.getInvitados().size());

        podcast.quitarInvitado(invitado);
        assertTrue(podcast.getInvitados().isEmpty());
    }

    @Test
    void losDetallesIncluyenAnfitrionYPlataforma() {
        String detalles = podcast.obtenerDetalles();

        assertTrue(detalles.contains("Anfitrion: Carlos Mena"));
        assertTrue(detalles.contains("Plataforma: Spotify"));
    }
}
