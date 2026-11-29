package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StreamingTest {

    @Test
    void guardaLosDatosDelStreaming() {
        Streaming streaming = new Streaming("Noche de juegos", 120, "Gaming", "ProPlayer", "Twitch", 350);

        assertEquals("ProPlayer", streaming.getStreamer());
        assertEquals("Twitch", streaming.getPlataforma());
        assertEquals(350, streaming.getEspectadores());
    }

    @Test
    void sumaEspectadores() {
        Streaming streaming = new Streaming("Noche de juegos", 120, "Gaming", "ProPlayer", "Twitch", 350);

        streaming.sumarEspectadores(50);

        assertEquals(400, streaming.getEspectadores());
    }

    @Test
    void losDetallesIncluyenLosEspectadores() {
        Streaming streaming = new Streaming("Noche de juegos", 120, "Gaming", "ProPlayer", "Twitch", 350);

        assertTrue(streaming.obtenerDetalles().contains("Espectadores: 350"));
    }
}
