package poo;

import controlador.ControladorContenido;
import repositorio.CsvRepository;
import repositorio.RepositorioContenido;
import vista.VistaConsola;

public class Main {
    public static void main(String[] args) {
        RepositorioContenido repositorio = new CsvRepository("data");
        VistaConsola vista = new VistaConsola();
        new ControladorContenido(repositorio, vista).iniciar();
    }
}
