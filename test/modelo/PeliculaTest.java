package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PeliculaTest {

    private Pelicula pelicula;

    @BeforeEach
    void crearPelicula() {
        pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner Bros");
    }

    @Test
    void empiezaSinActores() {
        assertTrue(pelicula.getActores().isEmpty());
        assertTrue(pelicula.obtenerDetalles().contains("(sin actores registrados)"));
    }

    @Test
    void agregaActores() {
        pelicula.agregarActor(new Actor("Leonardo DiCaprio", 52, "Estados Unidos"));

        assertEquals(1, pelicula.getActores().size());
        assertTrue(pelicula.obtenerDetalles().contains("Leonardo DiCaprio"));
    }

    @Test
    void quitaActores() {
        Actor actor = new Actor("Tom Hardy", 49, "Reino Unido");
        pelicula.agregarActor(actor);

        pelicula.quitarActor(actor);

        assertTrue(pelicula.getActores().isEmpty());
    }

    @Test
    void quitarUnActorQueNoEstaNoCambiaNada() {
        pelicula.agregarActor(new Actor("Tom Hardy", 49, "Reino Unido"));

        pelicula.quitarActor(new Actor("Otro", 30, "Chile"));

        assertEquals(1, pelicula.getActores().size());
    }

    @Test
    void losDetallesIncluyenElEstudio() {
        assertTrue(pelicula.obtenerDetalles().contains("Estudio: Warner Bros"));
    }
}
