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

## Idiomas

La interfaz está disponible en español e inglés. Al iniciar, se respeta la selección guardada; en una instalación nueva se usa el idioma del sistema si es inglés y, en los demás casos, español. El menú **Idioma** permite cambiarlo durante la partida y la selección se guarda en las preferencias del usuario.

Los recursos son `src/main/resources/com/msservices/geopolitik/i18n/messages_es.properties` y `messages_en.properties`; `i18n/I18n.java` carga los recursos para FXML y Java, y aplica formatos numéricos de cada idioma. Los nombres del catálogo que aparecen en las pantallas (recursos, armas, mejoras, gobiernos e infraestructuras) tienen traducción. Los nombres propios de países y provincias conservan el valor de los datos. El contenido nuevo de SQLite/JSON que no figure en el catálogo se muestra sin traducir hasta añadir sus equivalencias.

Para añadir textos de interfaz, agrega la misma clave a ambos archivos `.properties`, utiliza `%clave` en FXML y carga vistas mediante `I18n.loader(...)`; desde Java usa `I18n.text(...)`, `I18n.format(...)` o `I18n.catalog(...)`. Mantén las claves equivalentes en los dos idiomas.

## Documentación adicional

- [`docs/game-structure.yaml`](docs/game-structure.yaml): capas, consultas, esquema y relaciones del código.
- [`docs/diplomacia-es.md`](docs/diplomacia-es.md): estado y pendientes de diplomacia, en español.
- [`docs/diplomacia.md`](docs/diplomacia.md): documentación técnica ampliada de diplomacia, en inglés.
- [`docs/pendientes.md`](docs/pendientes.md): resumen en español de lo que falta y de los límites conocidos.

## Estado y limitaciones

La aplicación es un prototipo funcional en varias pantallas, no un juego completo. La base de datos se consulta, pero el código Java no persiste el estado de la partida. Algunas acciones visibles son prototipos o están desconectadas de la lógica del juego. Consulta `docs/pendientes.md` antes de asumir que una opción de interfaz está implementada.
