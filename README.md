# Sistema de Contenido Audiovisual — Unidad 4

Proyecto Java de consola que administra películas, series, documentales, podcasts y streaming; guarda y carga información en CSV.

## Estructura
- `src/modelo`: entidades de negocio.
- `src/vista`: interfaz de consola y enumeraciones.
- `src/controlador`: coordinación de acciones del usuario.
- `src/repositorio`: persistencia CSV y conversores por tipo.
- `test`: pruebas JUnit 5.
- `data`: CSV de entrada; `data_salida`: ejemplos de salida.

## Ejecutar
Importar como proyecto Java en Eclipse (JUnit 5 configurado en `.classpath`), ejecutar `poo.Main`.
El programa usa `data` como carpeta CSV por defecto. Se puede guardar desde el menú.

## Pruebas
Ejecutar las pruebas desde Eclipse: seleccionar la carpeta `test` y Run As > JUnit Test (JUnit 5).

## Diseño
MVC: `modelo` contiene entidades; `vista` solicita y presenta datos; `controlador` coordina; `repositorio` abstrae almacenamiento y aplica conversores.
`CsvRepository` acepta conversores por constructor (inyección de dependencias), para extender tipos sin alterar su lógica central.

## Cambios/refactorización
- Separación por paquetes (MVC y persistencia).
- Conversores por tipo de contenido.
- Repositorio abstraído por interfaz y excepciones propias.
- Lectura UTF-8, validación de filas y errores contextualizados.
- Escritura mediante archivo temporal y reemplazo atómico cuando el sistema de archivos lo permite.
- Copias defensivas al exponer colecciones de actores, temporadas e invitados.
- Búsqueda insensible a mayúsculas usando `Locale.ROOT`.
- Pruebas unitarias existentes para entidades, controlador y repositorio.
