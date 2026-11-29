package controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.ContenidoAudiovisual;
import modelo.Pelicula;
import modelo.Podcast;
import repositorio.RepositorioContenido;
import repositorio.RepositorioException;
import vista.VistaConsola;

/** Prueba el controlador con un repositorio falso en memoria y una vista que lee de un texto. */
class ControladorContenidoTest {

    /** Repositorio en memoria: permite comprobar qué se guardó sin tocar archivos. */
    private static class RepositorioEnMemoria implements RepositorioContenido {
        private final List<ContenidoAudiovisual> iniciales = new ArrayList<>();
        private List<ContenidoAudiovisual> guardados;
        private boolean fallaAlCargar;
        private boolean fallaAlGuardar;

        @Override
        public List<ContenidoAudiovisual> cargar() throws RepositorioException {
            if (fallaAlCargar) {
                throw new RepositorioException("archivo danado");
            }
            return new ArrayList<>(iniciales);
        }

        @Override
        public void guardar(List<ContenidoAudiovisual> contenidos) throws RepositorioException {
            if (fallaAlGuardar) {
                throw new RepositorioException("disco lleno");
            }
            guardados = new ArrayList<>(contenidos);
        }
    }

    private final PrintStream salidaOriginal = System.out;
    private ByteArrayOutputStream salida;
    private RepositorioEnMemoria repositorio;

    @BeforeEach
    void prepararSalida() {
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida));
        repositorio = new RepositorioEnMemoria();
    }

    @AfterEach
    void restaurarSalida() {
        System.setOut(salidaOriginal);
    }

    /** Ejecuta el programa con la entrada indicada (una línea por elemento). */
    private void ejecutar(String... lineas) {
        String entrada = String.join("\n", lineas) + "\n";
        VistaConsola vista = new VistaConsola(new Scanner(entrada));
        new ControladorContenido(repositorio, vista).iniciar();
    }

    private String textoMostrado() {
        return salida.toString();
    }

    @Test
    void salirSinGuardarNoEscribeNada() {
        ejecutar("0", "n");

        assertNull(repositorio.guardados);
        assertTrue(textoMostrado().contains("Hasta luego"));
    }

    @Test
    void salirGuardandoLlamaAlRepositorio() {
        ejecutar("0", "s");

        assertEquals(0, repositorio.guardados.size());
    }

    @Test
    void listaLosContenidosCargados() {
        repositorio.iniciales.add(new Pelicula("Inception", 148, "Ciencia ficcion", "Warner"));

        ejecutar("1", "0", "n");

        assertTrue(textoMostrado().contains("Se cargaron 1 contenidos"));
        assertTrue(textoMostrado().contains("Titulo: Inception"));
    }

    @Test
    void agregaUnaPeliculaConUnActor() {
        ejecutar("3", "1", "Matrix", "136", "Accion", "Warner",
                "s", "Keanu Reeves", "62", "Canada", "n",
                "5", "0", "n");

        assertEquals(1, repositorio.guardados.size());
        Pelicula pelicula = assertInstanceOf(Pelicula.class, repositorio.guardados.get(0));
        assertEquals("Matrix", pelicula.getTitulo());
        assertEquals(1, pelicula.getActores().size());
    }

    @Test
    void agregaUnPodcastSinInvitados() {
        ejecutar("3", "4", "Charla", "45", "Tecnologia", "Ana", "Spotify", "n",
                "5", "0", "n");

        assertInstanceOf(Podcast.class, repositorio.guardados.get(0));
    }

    @Test
    void repiteLaPreguntaSiLaDuracionNoEsValida() {
        ejecutar("3", "5", "Directo", "abc", "0", "90", "Gaming", "Pro", "Twitch", "100",
                "5", "0", "n");

        assertEquals(90, repositorio.guardados.get(0).getDuracionEnMinutos());
        assertTrue(textoMostrado().contains("Escriba un numero entero"));
        assertTrue(textoMostrado().contains("1 o mayor"));
    }

    @Test
    void eliminaUnContenidoExistente() {
        Pelicula pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner");
        repositorio.iniciales.add(pelicula);

        ejecutar("4", String.valueOf(pelicula.getId()), "s", "5", "0", "n");

        assertTrue(repositorio.guardados.isEmpty());
        assertTrue(textoMostrado().contains("Contenido eliminado"));
    }

    @Test
    void noEliminaSiElUsuarioNoConfirma() {
        Pelicula pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner");
        repositorio.iniciales.add(pelicula);

        ejecutar("4", String.valueOf(pelicula.getId()), "n", "5", "0", "n");

        assertEquals(1, repositorio.guardados.size());
    }

    @Test
    void eliminarUnIdInexistenteMuestraError() {
        repositorio.iniciales.add(new Pelicula("Inception", 148, "Ciencia ficcion", "Warner"));

        ejecutar("4", "999999", "5", "0", "n");

        assertEquals(1, repositorio.guardados.size());
        assertTrue(textoMostrado().contains("No existe un contenido con id 999999"));
    }

    @Test
    void buscaPorTituloSinImportarMayusculas() {
        repositorio.iniciales.add(new Pelicula("Inception", 148, "Ciencia ficcion", "Warner"));
        repositorio.iniciales.add(new Pelicula("Matrix", 136, "Accion", "Warner"));

        ejecutar("2", "INCEP", "0", "n");

        assertTrue(textoMostrado().contains("Titulo: Inception"));
        assertFalse(textoMostrado().contains("Titulo: Matrix"));
    }

    @Test
    void buscarSinResultadosAvisaAlUsuario() {
        ejecutar("2", "zzz", "0", "n");

        assertTrue(textoMostrado().contains("No hay contenidos para mostrar"));
    }

    @Test
    void siFallaLaCargaIniciaConListaVacia() {
        repositorio.fallaAlCargar = true;

        ejecutar("1", "0", "n");

        assertTrue(textoMostrado().contains("ERROR: archivo danado"));
        assertTrue(textoMostrado().contains("No hay contenidos para mostrar"));
    }

    @Test
    void siFallaElGuardadoMuestraElError() {
        repositorio.fallaAlGuardar = true;

        ejecutar("5", "0", "n");

        assertTrue(textoMostrado().contains("ERROR: disco lleno"));
    }

    @Test
    void unaOpcionInvalidaNoCierraElPrograma() {
        ejecutar("abc", "99", "0", "n");

        assertTrue(textoMostrado().contains("Opcion no valida"));
        assertTrue(textoMostrado().contains("Hasta luego"));
    }
}
