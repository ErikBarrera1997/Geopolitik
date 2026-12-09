# GEOPOLITIK

Juego de estrategia para un jugador construido con Java 21, JavaFX 21 y SQLite.

## Requisitos

- JDK 21
- Maven 3.9 o posterior
- JavaFX compatible con la plataforma (Maven resuelve las dependencias)

## Compilar y ejecutar

El proyecto Maven está dentro de `GEOPOLITIK/`. Ejecuta los comandos desde ese directorio:

```bash
mvn -B -q compile -DskipTests
mvn -B verify
mvn javafx:run
```

La aplicación usa rutas relativas para SQLite, imágenes y archivos JSON. Ejecutarla desde la raíz del repositorio puede crear una base vacía en una ubicación incorrecta y dejar recursos sin cargar.

## Estructura

- `src/main/java/`: aplicación JavaFX, controladores, acceso SQLite y lógica.
- `src/main/resources/com/msservices/geopolitik/views/`: vistas FXML.
- `src/main/resources/com/msservices/geopolitik/styles/`: estilos CSS.
- `db/middleeastdb.db`: base de datos del juego.
- `data/`, `img/`: datos auxiliares e imágenes.
- `docs/`: documentación técnica, diplomacia y pendientes conocidos.

El arranque pasa por `App`, que invoca `loadGlobalVariables.load()` para cargar la base, la partida, el mapa, imágenes, banderas, armas y acciones de combate. Las vistas se crean con FXML y sus controladores obtienen los datos de las consultas o de los cargadores estáticos.

## Idioma

La interfaz utiliza español (España) como idioma predeterminado. Las vistas cargadas por la aplicación reciben el `ResourceBundle` `com.msservices.geopolitik.i18n.messages_es`, gestionado por `i18n/I18n.java`. Los números mostrados al jugador deben formatearse con `I18n.formatNumber` para respetar los separadores españoles. Los nombres y descripciones que llegan desde SQLite o desde JSON se muestran como están almacenados; no existe todavía una traducción de esos datos ni un selector de idioma.

Para añadir o corregir textos traducibles, añade una clave a `src/main/resources/com/msservices/geopolitik/i18n/messages_es.properties`, usa `%clave` en FXML y carga la vista con `I18n.loader(...)`; en Java, usa `I18n.text(...)`.

## Documentación adicional

- [`docs/game-structure.yaml`](docs/game-structure.yaml): capas, consultas, esquema y relaciones del código.
- [`docs/diplomacia.md`](docs/diplomacia.md): detalle de la implementación actual de diplomacia (el documento está en inglés).
- [`docs/pendientes.md`](docs/pendientes.md): resumen en español de lo que falta y de los límites conocidos.

## Estado y limitaciones

La aplicación es un prototipo funcional en varias pantallas, no un juego completo. La base de datos se consulta, pero el código Java no persiste el estado de la partida. Algunas acciones visibles son prototipos o están desconectadas de la lógica del juego. Consulta `docs/pendientes.md` antes de asumir que una opción de interfaz está implementada.
