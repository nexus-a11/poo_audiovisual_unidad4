package controlador;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import modelo.Actor;
import modelo.ContenidoAudiovisual;
import modelo.Documental;
import modelo.Investigador;
import modelo.Invitado;
import modelo.Pelicula;
import modelo.Podcast;
import modelo.SerieDeTV;
import modelo.Streaming;
import repositorio.RepositorioContenido;
import repositorio.RepositorioException;
import vista.OpcionMenu;
import vista.TipoContenido;
import vista.VistaConsola;

/** Conecta la vista con el modelo y el repositorio. No imprime ni lee de consola directamente. */
public class ControladorContenido {

    private final RepositorioContenido repositorio;
    private final VistaConsola vista;
    private final List<ContenidoAudiovisual> contenidos = new ArrayList<>();

    public ControladorContenido(RepositorioContenido repositorio, VistaConsola vista) {
        this.repositorio = repositorio;
        this.vista = vista;
    }

    public void iniciar() {
        cargarContenidos();
        boolean continuar = true;
        while (continuar) {
            continuar = ejecutar(vista.pedirOpcionMenu());
        }
    }

    /** Ejecuta la opción elegida. Devuelve false cuando hay que terminar el programa. */
    private boolean ejecutar(OpcionMenu opcion) {
        switch (opcion) {
            case LISTAR:
                vista.mostrarContenidos(contenidos);
                return true;
            case BUSCAR:
                buscarPorTitulo();
                return true;
            case AGREGAR:
                agregarContenido();
                return true;
            case ELIMINAR:
                eliminarContenido();
                return true;
            case GUARDAR:
                guardarContenidos();
                return true;
            default:
                salir();
                return false;
        }
    }

    // ----------------------------------------------------------- ARCHIVOS

    private void cargarContenidos() {
        try {
            contenidos.addAll(repositorio.cargar());
            vista.mostrarMensaje("Se cargaron " + contenidos.size() + " contenidos.");
        } catch (RepositorioException e) {
            vista.mostrarError(e.getMessage());
            vista.mostrarMensaje("Se inicia con la lista vacia.");
        }
    }

    private void guardarContenidos() {
        try {
            repositorio.guardar(contenidos);
            vista.mostrarMensaje("Contenidos guardados correctamente.");
        } catch (RepositorioException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void salir() {
        if (vista.confirmar("Guardar los cambios antes de salir?")) {
            guardarContenidos();
        }
        vista.mostrarMensaje("Hasta luego.");
    }

    // ----------------------------------------------------- BUSCAR / ELIMINAR

    private void buscarPorTitulo() {
        String texto = vista.pedirTexto("Titulo a buscar").toLowerCase(Locale.ROOT);
        List<ContenidoAudiovisual> encontrados = new ArrayList<>();
        for (ContenidoAudiovisual contenido : contenidos) {
            if (contenido.getTitulo().toLowerCase(Locale.ROOT).contains(texto)) {
                encontrados.add(contenido);
            }
        }
        vista.mostrarContenidos(encontrados);
    }

    private void eliminarContenido() {
        int id = vista.pedirEntero("Id del contenido a eliminar");
        ContenidoAudiovisual contenido = buscarPorId(id);
        if (contenido == null) {
            vista.mostrarError("No existe un contenido con id " + id + ".");
        } else if (vista.confirmar("Seguro que desea eliminarlo?")) {
            contenidos.remove(contenido);
            vista.mostrarMensaje("Contenido eliminado.");
        }
    }

    private ContenidoAudiovisual buscarPorId(int id) {
        for (ContenidoAudiovisual contenido : contenidos) {
            if (contenido.getId() == id) {
                return contenido;
            }
        }
        return null;
    }

    // ------------------------------------------------------------ AGREGAR

    private void agregarContenido() {
        TipoContenido tipo = vista.pedirTipoContenido();
        DatosBasicos datos = pedirDatosBasicos();
        ContenidoAudiovisual nuevo;
        switch (tipo) {
            case PELICULA:
                nuevo = crearPelicula(datos);
                break;
            case SERIE:
                nuevo = crearSerie(datos);
                break;
            case DOCUMENTAL:
                nuevo = crearDocumental(datos);
                break;
            case PODCAST:
                nuevo = crearPodcast(datos);
                break;
            default:
                nuevo = crearStreaming(datos);
                break;
        }
        contenidos.add(nuevo);
        vista.mostrarMensaje("Contenido agregado con id " + nuevo.getId() + ".");
    }

    private DatosBasicos pedirDatosBasicos() {
        String titulo = vista.pedirTexto("Titulo");
        int duracion = vista.pedirEnteroMinimo("Duracion en minutos", 1);
        String genero = vista.pedirTexto("Genero");
        return new DatosBasicos(titulo, duracion, genero);
    }

    private ContenidoAudiovisual crearPelicula(DatosBasicos datos) {
        Pelicula pelicula = new Pelicula(datos.titulo, datos.duracion, datos.genero,
                vista.pedirTexto("Estudio"));
        while (vista.confirmar("Agregar un actor?")) {
            pelicula.agregarActor(new Actor(
                    vista.pedirTexto("Nombre del actor"),
                    vista.pedirEnteroMinimo("Edad", 0),
                    vista.pedirTexto("Pais")));
        }
        return pelicula;
    }

    private ContenidoAudiovisual crearSerie(DatosBasicos datos) {
        SerieDeTV serie = new SerieDeTV(datos.titulo, datos.duracion, datos.genero);
        while (vista.confirmar("Agregar una temporada?")) {
            serie.agregarTemporada(
                    vista.pedirEnteroMinimo("Numero de temporada", 1),
                    vista.pedirEnteroMinimo("Cantidad de capitulos", 1));
        }
        return serie;
    }

    private ContenidoAudiovisual crearDocumental(DatosBasicos datos) {
        Documental documental = new Documental(datos.titulo, datos.duracion, datos.genero,
                vista.pedirTexto("Tema"));
        if (vista.confirmar("Asignar un investigador?")) {
            documental.setInvestigador(new Investigador(
                    vista.pedirTexto("Nombre del investigador"),
                    vista.pedirTexto("Especialidad"),
                    vista.pedirEnteroMinimo("Anios de experiencia", 0)));
        }
        return documental;
    }

    private ContenidoAudiovisual crearPodcast(DatosBasicos datos) {
        Podcast podcast = new Podcast(datos.titulo, datos.duracion, datos.genero,
                vista.pedirTexto("Anfitrion"), vista.pedirTexto("Plataforma"));
        while (vista.confirmar("Agregar un invitado?")) {
            podcast.agregarInvitado(new Invitado(
                    vista.pedirTexto("Nombre del invitado"),
                    vista.pedirTexto("Profesion")));
        }
        return podcast;
    }

    private ContenidoAudiovisual crearStreaming(DatosBasicos datos) {
        return new Streaming(datos.titulo, datos.duracion, datos.genero,
                vista.pedirTexto("Streamer"),
                vista.pedirTexto("Plataforma"),
                vista.pedirEnteroMinimo("Espectadores", 0));
    }

    /** Datos que comparten todos los tipos de contenido. */
    private static class DatosBasicos {
        final String titulo;
        final int duracion;
        final String genero;

        DatosBasicos(String titulo, int duracion, String genero) {
            this.titulo = titulo;
            this.duracion = duracion;
            this.genero = genero;
        }
    }
}
