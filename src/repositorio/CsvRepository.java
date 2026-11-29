package repositorio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.Actor;
import modelo.ContenidoAudiovisual;
import modelo.Documental;
import modelo.Investigador;
import modelo.Invitado;
import modelo.Pelicula;
import modelo.Podcast;
import modelo.SerieDeTV;

/**
 * Guarda y carga los contenidos audiovisuales en archivos CSV (separador ';', UTF-8).
 * Archivos dentro de la carpeta indicada:
 *   contenidos.csv, actores.csv, temporadas.csv, investigadores.csv, invitados.csv
 * Si un archivo no existe se considera vacío (primera ejecución).
 *
 * La conversión de cada tipo de contenido la hace un {@link ConversorContenido}.
 */
public class CsvRepository implements RepositorioContenido {

    private static final String ARCHIVO_CONTENIDOS = "contenidos.csv";
    private static final String ARCHIVO_ACTORES = "actores.csv";
    private static final String ARCHIVO_TEMPORADAS = "temporadas.csv";
    private static final String ARCHIVO_INVESTIGADORES = "investigadores.csv";
    private static final String ARCHIVO_INVITADOS = "invitados.csv";

    private static final String CABECERA_CONTENIDOS =
            "tipo;id;titulo;duracionMinutos;genero;extra1;extra2;extra3";
    private static final String CABECERA_ACTORES = "idPelicula;nombre;edad;pais";
    private static final String CABECERA_TEMPORADAS = "idSerie;numero;capitulos";
    private static final String CABECERA_INVESTIGADORES =
            "idDocumental;nombre;especialidad;aniosExperiencia";
    private static final String CABECERA_INVITADOS = "idPodcast;nombre;profesion";

    private static final int COLUMNAS_CONTENIDOS = 8;

    private final Path carpeta;
    private final List<ConversorContenido> conversores;

    /** Usa los conversores de los 5 tipos que existen hoy. */
    public CsvRepository(String carpetaDatos) {
        this(carpetaDatos, Arrays.<ConversorContenido>asList(
                new ConversorPelicula(),
                new ConversorSerie(),
                new ConversorDocumental(),
                new ConversorPodcast(),
                new ConversorStreaming()));
    }

    /** Permite inyectar los conversores (DIP): así se agregan tipos nuevos sin editar esta clase. */
    public CsvRepository(String carpetaDatos, List<ConversorContenido> conversores) {
        this.carpeta = Paths.get(carpetaDatos);
        this.conversores = new ArrayList<>(conversores);
    }

    // ------------------------------------------------------------------ CARGAR

    @Override
    public List<ContenidoAudiovisual> cargar() throws RepositorioException {
        Map<Integer, ContenidoAudiovisual> contenidosPorId = cargarContenidos();
        cargarActores(contenidosPorId);
        cargarTemporadas(contenidosPorId);
        cargarInvestigadores(contenidosPorId);
        cargarInvitados(contenidosPorId);
        return new ArrayList<>(contenidosPorId.values());
    }

    private Map<Integer, ContenidoAudiovisual> cargarContenidos() throws RepositorioException {
        Map<Integer, ContenidoAudiovisual> contenidosPorId = new LinkedHashMap<>();
        for (LineaCsv linea : leerLineas(ARCHIVO_CONTENIDOS, COLUMNAS_CONTENIDOS)) {
            ContenidoAudiovisual contenido = crearContenido(linea);
            if (contenidosPorId.put(contenido.getId(), contenido) != null) {
                throw errorEnLinea(linea, "el id " + contenido.getId() + " está repetido", null);
            }
        }
        return contenidosPorId;
    }

    private ContenidoAudiovisual crearContenido(LineaCsv linea) throws RepositorioException {
        String tipo = linea.campos[0].trim();
        ConversorContenido conversor = buscarConversorPorTipo(tipo);
        if (conversor == null) {
            throw errorEnLinea(linea, "tipo de contenido desconocido: '" + tipo + "'", null);
        }
        try {
            return conversor.crear(linea.campos);
        } catch (NumberFormatException e) {
            throw errorEnLinea(linea, "hay un valor que debería ser un número entero", e);
        } catch (IllegalArgumentException e) {
            throw errorEnLinea(linea, e.getMessage(), e);
        }
    }

    private ConversorContenido buscarConversorPorTipo(String tipo) {
        for (ConversorContenido conversor : conversores) {
            if (conversor.getTipo().equalsIgnoreCase(tipo)) {
                return conversor;
            }
        }
        return null;
    }

    private void cargarActores(Map<Integer, ContenidoAudiovisual> contenidosPorId)
            throws RepositorioException {
        for (LineaCsv linea : leerLineas(ARCHIVO_ACTORES, 4)) {
            Pelicula pelicula = buscarContenido(contenidosPorId, linea, Pelicula.class);
            String[] c = linea.campos;
            pelicula.agregarActor(new Actor(c[1], aEntero(c[2], linea), c[3]));
        }
    }

    private void cargarTemporadas(Map<Integer, ContenidoAudiovisual> contenidosPorId)
            throws RepositorioException {
        for (LineaCsv linea : leerLineas(ARCHIVO_TEMPORADAS, 3)) {
            SerieDeTV serie = buscarContenido(contenidosPorId, linea, SerieDeTV.class);
            String[] c = linea.campos;
            serie.agregarTemporada(aEntero(c[1], linea), aEntero(c[2], linea));
        }
    }

    private void cargarInvestigadores(Map<Integer, ContenidoAudiovisual> contenidosPorId)
            throws RepositorioException {
        for (LineaCsv linea : leerLineas(ARCHIVO_INVESTIGADORES, 4)) {
            Documental documental = buscarContenido(contenidosPorId, linea, Documental.class);
            String[] c = linea.campos;
            documental.setInvestigador(new Investigador(c[1], c[2], aEntero(c[3], linea)));
        }
    }

    private void cargarInvitados(Map<Integer, ContenidoAudiovisual> contenidosPorId)
            throws RepositorioException {
        for (LineaCsv linea : leerLineas(ARCHIVO_INVITADOS, 3)) {
            Podcast podcast = buscarContenido(contenidosPorId, linea, Podcast.class);
            String[] c = linea.campos;
            podcast.agregarInvitado(new Invitado(c[1], c[2]));
        }
    }

    /** Busca el contenido dueño de la línea (primera columna = id) y verifica su tipo. */
    private <T extends ContenidoAudiovisual> T buscarContenido(
            Map<Integer, ContenidoAudiovisual> contenidosPorId, LineaCsv linea, Class<T> tipo)
            throws RepositorioException {
        int id = aEntero(linea.campos[0], linea);
        ContenidoAudiovisual contenido = contenidosPorId.get(id);
        if (!tipo.isInstance(contenido)) {
            throw errorEnLinea(linea, "no existe un(a) " + tipo.getSimpleName()
                    + " con id " + id + " en " + ARCHIVO_CONTENIDOS, null);
        }
        return tipo.cast(contenido);
    }

    // ----------------------------------------------------------------- GUARDAR

    @Override
    public void guardar(List<ContenidoAudiovisual> contenidos) throws RepositorioException {
        SalidaCsv salida = new SalidaCsv();
        for (ContenidoAudiovisual contenido : contenidos) {
            buscarConversorPara(contenido).escribir(contenido, salida);
        }
        crearCarpeta();
        escribirArchivo(ARCHIVO_CONTENIDOS, CABECERA_CONTENIDOS, salida.getContenidos());
        escribirArchivo(ARCHIVO_ACTORES, CABECERA_ACTORES, salida.getActores());
        escribirArchivo(ARCHIVO_TEMPORADAS, CABECERA_TEMPORADAS, salida.getTemporadas());
        escribirArchivo(ARCHIVO_INVESTIGADORES, CABECERA_INVESTIGADORES, salida.getInvestigadores());
        escribirArchivo(ARCHIVO_INVITADOS, CABECERA_INVITADOS, salida.getInvitados());
    }

    private ConversorContenido buscarConversorPara(ContenidoAudiovisual contenido)
            throws RepositorioException {
        for (ConversorContenido conversor : conversores) {
            if (conversor.soporta(contenido)) {
                return conversor;
            }
        }
        throw new RepositorioException(
                "Tipo no soportado: " + contenido.getClass().getSimpleName());
    }

    // ----------------------------------------------------- LECTURA / ESCRITURA

    private List<LineaCsv> leerLineas(String nombreArchivo, int columnasMinimas)
            throws RepositorioException {
        Path ruta = carpeta.resolve(nombreArchivo);
        List<LineaCsv> lineas = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return lineas;
        }
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            lector.readLine(); // cabecera
            int numeroLinea = 1;
            String texto;
            while ((texto = lector.readLine()) != null) {
                numeroLinea++;
                if (texto.trim().isEmpty()) {
                    continue;
                }
                String[] campos = texto.split(SalidaCsv.SEPARADOR, -1);
                LineaCsv linea = new LineaCsv(nombreArchivo, numeroLinea, campos);
                if (campos.length < columnasMinimas) {
                    throw errorEnLinea(linea, "se esperaban " + columnasMinimas
                            + " columnas y hay " + campos.length, null);
                }
                lineas.add(linea);
            }
        } catch (IOException e) {
            throw new RepositorioException("No se pudo leer el archivo " + ruta, e);
        }
        return lineas;
    }

    private void crearCarpeta() throws RepositorioException {
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new RepositorioException("No se pudo crear la carpeta " + carpeta, e);
        }
    }

    /** Escribe en un archivo temporal y lo mueve al final, para no dejar archivos a medias. */
    private void escribirArchivo(String nombreArchivo, String cabecera, List<String> filas)
            throws RepositorioException {
        Path destino = carpeta.resolve(nombreArchivo);
        Path temporal = carpeta.resolve(nombreArchivo + ".tmp");
        try (BufferedWriter escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            escritor.write(cabecera);
            escritor.newLine();
            for (String fila : filas) {
                escritor.write(fila);
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new RepositorioException("No se pudo escribir el archivo " + destino, e);
        }
        try {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            try {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException segundoError) {
                throw new RepositorioException("No se pudo reemplazar el archivo " + destino, segundoError);
            }
        } catch (IOException e) {
            throw new RepositorioException("No se pudo reemplazar el archivo " + destino, e);
        }
    }

    // ---------------------------------------------------------------- UTILIDADES

    private static int aEntero(String valor, LineaCsv linea) throws RepositorioException {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw errorEnLinea(linea, "'" + valor + "' no es un número entero", e);
        }
    }

    private static RepositorioException errorEnLinea(LineaCsv linea, String detalle, Throwable causa) {
        return new RepositorioException(
                linea.archivo + ", línea " + linea.numero + ": " + detalle, causa);
    }

    /** Una línea de datos ya separada en columnas, con su origen para los mensajes de error. */
    private static class LineaCsv {
        final String archivo;
        final int numero;
        final String[] campos;

        LineaCsv(String archivo, int numero, String[] campos) {
            this.archivo = archivo;
            this.numero = numero;
            this.campos = campos;
        }
    }
}
