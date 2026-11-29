package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SerieDeTVTest {

    @Test
    void empiezaSinTemporadas() {
        SerieDeTV serie = new SerieDeTV("Breaking Bad", 47, "Drama");

        assertEquals(0, serie.getCantidadTemporadas());
        assertTrue(serie.obtenerDetalles().contains("(sin temporadas registradas)"));
    }

    @Test
    void agregaTemporadasEnOrden() {
        SerieDeTV serie = new SerieDeTV("Breaking Bad", 47, "Drama");

        serie.agregarTemporada(1, 7);
        serie.agregarTemporada(2, 13);

        assertEquals(2, serie.getCantidadTemporadas());
        assertEquals(1, serie.getTemporadas().get(0).getNumero());
        assertEquals(13, serie.getTemporadas().get(1).getNumCapitulos());
    }

    @Test
    void losDetallesMuestranLasTemporadas() {
        SerieDeTV serie = new SerieDeTV("Breaking Bad", 47, "Drama");
        serie.agregarTemporada(1, 7);

        String detalles = serie.obtenerDetalles();

        assertTrue(detalles.contains("SERIE DE TV"));
        assertTrue(detalles.contains("Temporada 1 (7 capitulos)"));
    }
}
