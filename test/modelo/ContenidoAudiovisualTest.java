package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ContenidoAudiovisualTest {

    @Test
    void creaContenidoConLosDatosIndicados() {
        Pelicula pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner Bros");

        assertEquals("Inception", pelicula.getTitulo());
        assertEquals(148, pelicula.getDuracionEnMinutos());
        assertEquals("Ciencia ficcion", pelicula.getGenero());
    }

    @Test
    void asignaIdsConsecutivos() {
        Pelicula primera = new Pelicula("Uno", 90, "Drama", "Estudio");
        Pelicula segunda = new Pelicula("Dos", 90, "Drama", "Estudio");

        assertEquals(primera.getId() + 1, segunda.getId());
    }

    @Test
    void conservaElIdIndicadoYLosSiguientesSonMayores() {
        Pelicula cargada = new Pelicula(500, "Cargada", 100, "Drama", "Estudio");
        Pelicula nueva = new Pelicula("Nueva", 100, "Drama", "Estudio");

        assertEquals(500, cargada.getId());
        assertTrue(nueva.getId() > 500);
    }

    @Test
    void rechazaTituloVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pelicula("   ", 100, "Drama", "Estudio"));
    }

    @Test
    void rechazaTituloNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pelicula(null, 100, "Drama", "Estudio"));
    }

    @Test
    void rechazaDuracionCeroONegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pelicula("Titulo", 0, "Drama", "Estudio"));
        assertThrows(IllegalArgumentException.class,
                () -> new Pelicula("Titulo", -5, "Drama", "Estudio"));
    }

    @Test
    void rechazaGeneroVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pelicula("Titulo", 100, "", "Estudio"));
    }

    @Test
    void lasModificacionesTambienSeValidan() {
        Pelicula pelicula = new Pelicula("Titulo", 100, "Drama", "Estudio");

        assertThrows(IllegalArgumentException.class, () -> pelicula.setDuracionEnMinutos(0));
        assertThrows(IllegalArgumentException.class, () -> pelicula.setTitulo(""));
        assertEquals(100, pelicula.getDuracionEnMinutos());
        assertEquals("Titulo", pelicula.getTitulo());
    }

    @Test
    void permiteCambiarTituloConUnValorValido() {
        Pelicula pelicula = new Pelicula("Titulo", 100, "Drama", "Estudio");

        pelicula.setTitulo("Nuevo titulo");

        assertEquals("Nuevo titulo", pelicula.getTitulo());
    }

    @Test
    void losDetallesIncluyenLosDatosComunes() {
        Pelicula pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner Bros");

        String detalles = pelicula.obtenerDetalles();

        assertTrue(detalles.contains("PELICULA"));
        assertTrue(detalles.contains("Titulo: Inception"));
        assertTrue(detalles.contains("Duracion en minutos: 148"));
        assertTrue(detalles.contains("Genero: Ciencia ficcion"));
    }
}
