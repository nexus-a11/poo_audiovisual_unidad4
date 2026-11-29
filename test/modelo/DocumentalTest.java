package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DocumentalTest {

    @Test
    void empiezaSinInvestigador() {
        Documental documental = new Documental("Cosmos", 45, "Ciencia", "Astronomia");

        assertNull(documental.getInvestigador());
        assertTrue(documental.obtenerDetalles().contains("(sin investigador asignado)"));
    }

    @Test
    void asignaInvestigador() {
        Documental documental = new Documental("Cosmos", 45, "Ciencia", "Astronomia");

        documental.setInvestigador(new Investigador("Carl Sagan", "Astronomia", 40));

        assertEquals("Carl Sagan", documental.getInvestigador().getNombre());
        assertEquals(40, documental.getInvestigador().getAniosExperiencia());
        assertTrue(documental.obtenerDetalles().contains("Carl Sagan"));
    }

    @Test
    void losDetallesIncluyenElTema() {
        Documental documental = new Documental("Cosmos", 45, "Ciencia", "Astronomia");

        assertTrue(documental.obtenerDetalles().contains("Tema: Astronomia"));
    }
}
