# Contenido Audiovisual

Sistema en Java para administrar contenido audiovisual (peliculas, series de TV, documentales, podcasts y streamings) con persistencia en archivos CSV y una interfaz de consola.

Proyecto de **Programacion Orientada a Objetos**, Universidad Politecnica Salesiana.
Tarea de la Unidad 4: *Programacion Limpia* (codigo limpio, SOLID, MVC y pruebas unitarias).

- Autor: Alejandro Granda
- Repositorio: https://github.com/nexus-a11/poo_audiovisual

## Funcionalidades

- Listar, buscar por titulo, agregar y eliminar contenidos desde un menu de consola.
- Los cinco tipos de contenido, con sus datos asociados: actores (pelicula), temporadas (serie), investigador (documental) e invitados (podcast).
- Lectura de datos desde archivos CSV al iniciar y escritura del estado actual al guardar.
- Validacion de datos en el modelo y en la entrada por consola.
- Errores de archivo con mensaje claro (archivo y numero de linea).

## Estructura del proyecto

```
poo_audiovisual_unidad4
 ├─ src
 │   ├─ modelo           Clases de negocio: ContenidoAudiovisual y sus subclases, Actor, Temporada, Investigador, Invitado
 │   ├─ vista            VistaConsola, OpcionMenu, TipoContenido
 │   ├─ controlador      ControladorContenido
 │   ├─ repositorio      Interfaces del repositorio, CsvRepository, conversores por tipo, SalidaCsv, RepositorioException
 │   └─ poo              Main (punto de entrada)
 ├─ test                 Pruebas JUnit 5 (modelo, repositorio, controlador)
 ├─ data                 Archivos CSV con los datos iniciales
 └─ Diagrama_modelo.png  Diagrama de clase del modelo
 └─ diagrama_mvc.png     Diagrama de MVC y repositorio
 └─ README.md
```

## Requisitos

- Java 8 o superior (JDK).
- Eclipse IDE (se probo en Eclipse; cualquier IDE con soporte JUnit 5 sirve).
- JUnit 5 (viene incluido en Eclipse: *Build Path > Add Library > JUnit 5*).

## Como clonar y ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/nexus-a11/poo_audiovisual.git
   ```
2. En Eclipse: **File > Import > General > Existing Projects into Workspace** y seleccionar la carpeta clonada.
3. Comprobar que la carpeta `test` esta como *Source Folder* y que JUnit 5 esta en el *Build Path*.
4. Ejecutar la clase `poo.Main` (clic derecho > **Run As > Java Application**).

El programa lee los CSV de la carpeta `data`, que debe estar en la **raiz del proyecto**, al lado de `src`.

### Uso del menu

```
1. Listar contenidos
2. Buscar por titulo
3. Agregar contenido
4. Eliminar contenido
5. Guardar en archivos
0. Salir
```

Los cambios solo se escriben en los CSV con la opcion 5, o al salir si se acepta guardar.

## Como ejecutar las pruebas

En Eclipse: clic derecho en la carpeta `test` > **Run As > JUnit Test**.

Las pruebas cubren:

| Paquete | Que prueba |
|---|---|
| `modelo` | Creacion y validacion de datos, ids, agregar y quitar elementos asociados, textos de detalles |
| `repositorio` | Guardar y cargar los 5 tipos, carpeta vacia o inexistente, errores de formato con archivo y linea |
| `controlador` | Flujos del menu con un repositorio falso en memoria y una vista que lee de un texto |

## Formato de los archivos CSV

Separador `;`, codificacion UTF-8, con una linea de cabecera. Los archivos que no existen se consideran vacios.

| Archivo | Columnas |
|---|---|
| `contenidos.csv` | `tipo;id;titulo;duracionMinutos;genero;extra1;extra2;extra3` |
| `actores.csv` | `idPelicula;nombre;edad;pais` |
| `temporadas.csv` | `idSerie;numero;capitulos` |
| `investigadores.csv` | `idDocumental;nombre;especialidad;aniosExperiencia` |
| `invitados.csv` | `idPodcast;nombre;profesion` |

Las columnas `extra` de `contenidos.csv` dependen del tipo:

| Tipo | extra1 | extra2 | extra3 |
|---|---|---|---|
| `PELICULA` | estudio | | |
| `SERIE` | | | |
| `DOCUMENTAL` | tema | | |
| `PODCAST` | anfitrion | plataforma | |
| `STREAMING` | streamer | plataforma | espectadores |

## Cambios realizados

### Etapa 1: manejo de archivos
- `CsvRepository` lee y escribe los cinco archivos CSV con `try-with-resources` y UTF-8.
- Excepcion propia `RepositorioException` con el archivo y la linea del error.
- La escritura se hace primero en un archivo temporal y luego se mueve, para no dejar archivos a medias.
- Los contenidos cargados conservan su `id` (constructor adicional en el modelo).

### Etapa 2: refactorizacion y co4digo limpio
- Codigo duplicado de `mostrarDetalles()` eliminado con el patron *Template Method*: la clase base arma lo comun y cada subclase solo aporta lo suyo.
- Metodos pequeños y con un solo proposito; constantes con nombre en lugar de textos repetidos.
- Comentarios redundantes eliminados.

### Etapa 3: principios SOLID

| Principio | Aplicacion |
|---|---|
| **S**RP | El modelo guarda datos, `CsvRepository` maneja archivos, `SalidaCsv` conoce el formato de las filas y la vista imprime |
| **O**CP | Un `ConversorContenido` por tipo: un tipo nuevo se agrega con una clase nueva, sin editar `CsvRepository` |
| **L**SP | Las subclases de `ContenidoAudiovisual` sustituyen a la base sin cambiar su comportamiento esperado |
| **I**SP | `LectorContenido` y `EscritorContenido` por separado; `RepositorioContenido` las une |
| **D**IP | El controlador depende de `RepositorioContenido` (interfaz) y `CsvRepository` recibe sus conversores por constructor |

### Etapa 4: patron MVC
- **Modelo:** clases de negocio; devuelven su texto con `obtenerDetalles()` y no imprimen.
- **Vista:** `VistaConsola` solo lee y muestra informacion.
- **Controlador:** `ControladorContenido` conecta la vista con el modelo y el repositorio.

### Etapa 5: pruebas unitarias
- 59 pruebas con JUnit 5 en la carpeta `test`, con casos normales, casos límite y casos de error.

## Diagramas de clases

Modelo:

![Diagrama del modelo](arquitectura_completa.png)

Arquitectura MVC y repositorio:

![Diagrama MVC](diagrama_mvc.png)
