package vista;

import java.util.List;
import java.util.Scanner;

import modelo.ContenidoAudiovisual;

/** Vista de consola: solo muestra información y pide datos. No contiene lógica de negocio. */
public class VistaConsola {

    private final Scanner scanner;

    public VistaConsola() {
        this(new Scanner(System.in));
    }

    public VistaConsola(Scanner scanner) {
        this.scanner = scanner;
    }

    // ------------------------------------------------------------------ SALIDA

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    public void mostrarContenidos(List<ContenidoAudiovisual> contenidos) {
        if (contenidos.isEmpty()) {
            mostrarMensaje("No hay contenidos para mostrar.");
            return;
        }
        for (ContenidoAudiovisual contenido : contenidos) {
            mostrarMensaje(contenido.obtenerDetalles());
        }
    }

    // ------------------------------------------------------------------ MENUS

    public OpcionMenu pedirOpcionMenu() {
        while (true) {
            mostrarMensaje("\n=== CONTENIDO AUDIOVISUAL ===");
            for (OpcionMenu opcion : OpcionMenu.values()) {
                mostrarMensaje(opcion.getNumero() + ". " + opcion.getDescripcion());
            }
            OpcionMenu opcion = OpcionMenu.desdeNumero(pedirEntero("Elija una opcion"));
            if (opcion != null) {
                return opcion;
            }
            mostrarError("Opcion no valida.");
        }
    }

    public TipoContenido pedirTipoContenido() {
        while (true) {
            mostrarMensaje("\nTipo de contenido:");
            for (TipoContenido tipo : TipoContenido.values()) {
                mostrarMensaje(tipo.getNumero() + ". " + tipo.getDescripcion());
            }
            TipoContenido tipo = TipoContenido.desdeNumero(pedirEntero("Elija el tipo"));
            if (tipo != null) {
                return tipo;
            }
            mostrarError("Tipo no valido.");
        }
    }

    // ----------------------------------------------------------------- ENTRADA

    public String pedirTexto(String etiqueta) {
        while (true) {
            System.out.print(etiqueta + ": ");
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            mostrarError("El texto no puede estar vacio.");
        }
    }

    public int pedirEntero(String etiqueta) {
        while (true) {
            System.out.print(etiqueta + ": ");
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                mostrarError("Escriba un numero entero.");
            }
        }
    }

    public int pedirEnteroMinimo(String etiqueta, int minimo) {
        while (true) {
            int valor = pedirEntero(etiqueta);
            if (valor >= minimo) {
                return valor;
            }
            mostrarError("El valor debe ser " + minimo + " o mayor.");
        }
    }

    public boolean confirmar(String pregunta) {
        while (true) {
            System.out.print(pregunta + " (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if (respuesta.equals("s")) {
                return true;
            }
            if (respuesta.equals("n")) {
                return false;
            }
            mostrarError("Responda s o n.");
        }
    }
}
