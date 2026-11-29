package repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modelo.Actor;
import modelo.ContenidoAudiovisual;
import modelo.Documental;
import modelo.Investigador;
import modelo.Invitado;
import modelo.Pelicula;
import modelo.Podcast;
import modelo.SerieDeTV;
import modelo.Streaming;

class CsvRepositoryTest {

    private static final String CABECERA = "tipo;id;titulo;duracionMinutos;genero;extra1;extra2;extra3";

    @TempDir
    Path carpeta;

    private CsvRepository repositorio() {
        return new CsvRepository(carpeta.toString());
    }

    private void escribir(String archivo, String... lineas) throws IOException {
        Files.write(carpeta.resolve(archivo), Arrays.asList(lineas), StandardCharsets.UTF_8);
    }

    private String mensajeDeErrorAlCargar() {
        RepositorioException error = assertThrows(RepositorioException.class, () -> repositorio().cargar());
        return error.getMessage();
    }

    // ------------------------------------------------------------ casos normales

    @Test
    void cargaListaVaciaSiNoHayArchivos() throws RepositorioException {
        assertTrue(repositorio().cargar().isEmpty());
    }

    @Test
    void cargaPeliculaConSusActores() throws Exception {
        escribir("contenidos.csv", CABECERA, "PELICULA;0;Inception;148;Ciencia ficcion;Warner Bros;;");
        escribir("actores.csv", "idPelicula;nombre;edad;pais", "0;Tom Hardy;49;Reino Unido");

        List<ContenidoAudiovisual> contenidos = repositorio().cargar();

        assertEquals(1, contenidos.size());
        Pelicula pelicula = assertInstanceOf(Pelicula.class, contenidos.get(0));
        assertEquals("Inception", pelicula.getTitulo());
        assertEquals("Warner Bros", pelicula.getEstudio());
        assertEquals(1, pelicula.getActores().size());
        assertEquals("Tom Hardy", pelicula.getActores().get(0).getNombre());
    }

    @Test
    void guardarYCargarConservaTodosLosTipos() throws RepositorioException {
        Pelicula pelicula = new Pelicula("Inception", 148, "Ciencia ficcion", "Warner Bros");
        pelicula.agregarActor(new Actor("Tom Hardy", 49, "Reino Unido"));
        SerieDeTV serie = new SerieDeTV("Breaking Bad", 47, "Drama");
        serie.agregarTemporada(1, 7);
        serie.agregarTemporada(2, 13);
        Documental documental = new Documental("Cosmos", 45, "Ciencia", "Astronomia");
        documental.setInvestigador(new Investigador("Carl Sagan", "Astronomia", 40));
        Podcast podcast = new Podcast("El Pabellon", 127, "Terror", "Carlos Mena", "Spotify");
        podcast.agregarInvitado(new Invitado("Tomas Delgado", "Comediante"));
        Streaming streaming = new Streaming("Noche de juegos", 120, "Gaming", "ProPlayer", "Twitch", 350);
        List<ContenidoAudiovisual> originales = Arrays.<ContenidoAudiovisual>asList(
                pelicula, serie, documental, podcast, streaming);

        repositorio().guardar(originales);
        List<ContenidoAudiovisual> cargados = repositorio().cargar();

        assertEquals(5, cargados.size());
        for (int i = 0; i < originales.size(); i++) {
            assertEquals(originales.get(i).getId(), cargados.get(i).getId());
            assertEquals(originales.get(i).obtenerDetalles(), cargados.get(i).obtenerDetalles());
        }
    }

    @Test
    void guardarCreaLaCarpetaSiNoExiste() throws RepositorioException {
        Path nueva = carpeta.resolve("subcarpeta");

        new CsvRepository(nueva.toString()).guardar(new ArrayList<ContenidoAudiovisual>());

        assertTrue(Files.exists(nueva.resolve("contenidos.csv")));
    }

    @Test
    void guardarListaVaciaDejaSoloLaCabecera() throws Exception {
        repositorio().guardar(new ArrayList<ContenidoAudiovisual>());

        List<String> lineas = Files.readAllLines(carpeta.resolve("contenidos.csv"), StandardCharsets.UTF_8);
        assertEquals(1, lineas.size());
    }

    @Test
    void guardarNoDejaArchivosTemporales() throws Exception {
        repositorio().guardar(Arrays.<ContenidoAudiovisual>asList(
                new Pelicula("Titulo", 100, "Drama", "Estudio")));

        try (java.util.stream.Stream<Path> archivos = Files.list(carpeta)) {
            assertTrue(archivos.noneMatch(ruta -> ruta.toString().endsWith(".tmp")));
        }
    }

    @Test
    void elPuntoYComaDelTextoNoRompeElFormato() throws RepositorioException {
        Pelicula pelicula = new Pelicula("A;B", 100, "Drama", "Estudio");

        repositorio().guardar(Arrays.<ContenidoAudiovisual>asList(pelicula));
        List<ContenidoAudiovisual> cargados = repositorio().cargar();

        assertEquals(1, cargados.size());
        assertEquals("A,B", cargados.get(0).getTitulo());
    }

    @Test
    void ignoraLineasVacias() throws Exception {
        escribir("contenidos.csv", CABECERA, "", "PELICULA;0;Inception;148;Ciencia ficcion;Warner Bros;;", "");

        assertEquals(1, repositorio().cargar().size());
    }

    // ------------------------------------------------------- casos excepcionales

    @Test
    void numeroInvalidoIndicaElArchivoYLaLinea() throws Exception {
        escribir("contenidos.csv", CABECERA, "PELICULA;0;Inception;abc;Ciencia ficcion;Warner Bros;;");

        String mensaje = mensajeDeErrorAlCargar();

        assertTrue(mensaje.contains("contenidos.csv"));
        assertTrue(mensaje.contains("línea 2"));
    }

    @Test
    void tipoDesconocidoLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA, "ANIME;0;Naruto;24;Accion;;;");

        assertTrue(mensajeDeErrorAlCargar().contains("ANIME"));
    }

    @Test
    void faltanColumnasLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA, "PELICULA;0;Inception");

        assertTrue(mensajeDeErrorAlCargar().contains("columnas"));
    }

    @Test
    void idRepetidoLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA,
                "PELICULA;0;Uno;100;Drama;Estudio;;",
                "PELICULA;0;Dos;100;Drama;Estudio;;");

        assertTrue(mensajeDeErrorAlCargar().contains("repetido"));
    }

    @Test
    void duracionInvalidaEnElArchivoLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA, "PELICULA;0;Uno;0;Drama;Estudio;;");

        assertTrue(mensajeDeErrorAlCargar().contains("duracion"));
    }

    @Test
    void actorDeUnaPeliculaInexistenteLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA, "PELICULA;0;Inception;148;Ciencia ficcion;Warner Bros;;");
        escribir("actores.csv", "idPelicula;nombre;edad;pais", "7;Tom Hardy;49;Reino Unido");

        assertTrue(mensajeDeErrorAlCargar().contains("actores.csv"));
    }

    @Test
    void actorAsociadoAUnaSerieLanzaExcepcion() throws Exception {
        escribir("contenidos.csv", CABECERA, "SERIE;0;Breaking Bad;47;Drama;;;");
        escribir("actores.csv", "idPelicula;nombre;edad;pais", "0;Tom Hardy;49;Reino Unido");

        assertTrue(mensajeDeErrorAlCargar().contains("Pelicula"));
    }

    @Test
    void sinConversorParaUnTipoNoSePuedeGuardar() {
        CsvRepository soloPeliculas = new CsvRepository(carpeta.toString(),
                Arrays.<ConversorContenido>asList(new ConversorPelicula()));
        List<ContenidoAudiovisual> contenidos = Arrays.<ContenidoAudiovisual>asList(
                new SerieDeTV("Serie", 40, "Drama"));

        assertThrows(RepositorioException.class, () -> soloPeliculas.guardar(contenidos));
    }

    @Test
    void conUnSoloConversorLosOtrosTiposSonDesconocidos() throws Exception {
        escribir("contenidos.csv", CABECERA, "SERIE;0;Breaking Bad;47;Drama;;;");
        CsvRepository soloPeliculas = new CsvRepository(carpeta.toString(),
                Arrays.<ConversorContenido>asList(new ConversorPelicula()));

        assertThrows(RepositorioException.class, soloPeliculas::cargar);
    }

    @Test
    void siLaRutaEsUnArchivoNoSePuedeGuardar() throws Exception {
        Path archivo = Files.createFile(carpeta.resolve("no_es_carpeta"));

        CsvRepository repositorio = new CsvRepository(archivo.toString());

        assertThrows(RepositorioException.class,
                () -> repositorio.guardar(new ArrayList<ContenidoAudiovisual>()));
    }
}
