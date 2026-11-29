# Diagrama de clases (Mermaid)

```mermaid
classDiagram
 class ContenidoAudiovisual
 class Pelicula
 class SerieDeTV
 class Documental
 class Podcast
 class Streaming
 ContenidoAudiovisual <|-- Pelicula
 ContenidoAudiovisual <|-- SerieDeTV
 ContenidoAudiovisual <|-- Documental
 ContenidoAudiovisual <|-- Podcast
 ContenidoAudiovisual <|-- Streaming
 Pelicula *-- Actor
 SerieDeTV *-- Temporada
 Documental o-- Investigador
 Podcast o-- Invitado
 class RepositorioContenido
 class CsvRepository
 RepositorioContenido <|.. CsvRepository
 class ConversorContenido
 ConversorContenido <|.. ConversorPelicula
 ConversorContenido <|.. ConversorSerie
 ConversorContenido <|.. ConversorDocumental
 ConversorContenido <|.. ConversorPodcast
 ConversorContenido <|.. ConversorStreaming
 CsvRepository o-- ConversorContenido
 ControladorContenido --> RepositorioContenido
 ControladorContenido --> VistaConsola
```
