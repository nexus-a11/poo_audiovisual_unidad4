package repositorio;

import modelo.ContenidoAudiovisual;
import modelo.Documental;

public class ConversorDocumental implements ConversorContenido {

    @Override
    public String getTipo() { return "DOCUMENTAL"; }

    @Override
    public boolean soporta(ContenidoAudiovisual contenido) { return contenido instanceof Documental; }

    @Override
    public ContenidoAudiovisual crear(String[] fila) {
        return new Documental(Integer.parseInt(fila[1].trim()), fila[2],
                Integer.parseInt(fila[3].trim()), fila[4], fila[5]);
    }

    @Override
    public void escribir(ContenidoAudiovisual contenido, SalidaCsv salida) {
        Documental documental = (Documental) contenido;
        salida.agregarContenido(getTipo(), documental, documental.getTema(), "", "");
        if (documental.getInvestigador() != null) {
            salida.agregarInvestigador(documental.getId(), documental.getInvestigador());
        }
    }
}
