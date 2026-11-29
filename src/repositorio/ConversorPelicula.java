package repositorio;

import modelo.Actor;
import modelo.ContenidoAudiovisual;
import modelo.Pelicula;

public class ConversorPelicula implements ConversorContenido {

    @Override
    public String getTipo() { return "PELICULA"; }

    @Override
    public boolean soporta(ContenidoAudiovisual contenido) { return contenido instanceof Pelicula; }

    @Override
    public ContenidoAudiovisual crear(String[] fila) {
        return new Pelicula(Integer.parseInt(fila[1].trim()), fila[2],
                Integer.parseInt(fila[3].trim()), fila[4], fila[5]);
    }

    @Override
    public void escribir(ContenidoAudiovisual contenido, SalidaCsv salida) {
        Pelicula pelicula = (Pelicula) contenido;
        salida.agregarContenido(getTipo(), pelicula, pelicula.getEstudio(), "", "");
        for (Actor actor : pelicula.getActores()) {
            salida.agregarActor(pelicula.getId(), actor);
        }
    }
}
