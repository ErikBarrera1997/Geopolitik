# GEOPOLITIK

[![Java CI](https://github.com/ErikBarrera1997/Geopolitik/actions/workflows/java-ci.yml/badge.svg?branch=main)](https://github.com/ErikBarrera1997/Geopolitik/actions/workflows/java-ci.yml)

Juego de estrategia para un jugador construido con Java 21, JavaFX 21 y SQLite.

## Requisitos

- JDK 21
- Maven 3.9 o posterior
- JavaFX compatible con la plataforma (Maven resuelve las dependencias)

## Compilar y ejecutar

El proyecto Maven vive en `GEOPOLITIK/`. Ejecuta los comandos desde ese directorio:

```bash
cd GEOPOLITIK
mvn -B -q compile -DskipTests
mvn -B verify
mvn javafx:run
```

La aplicación usa rutas relativas para SQLite, imágenes y archivos JSON. Ejecutarla desde la raíz del repositorio puede crear una base vacía en una ubicación incorrecta y dejar recursos sin cargar; hazlo siempre desde `GEOPOLITIK/`.

Nota: `mvn verify` compila y empaqueta, pero el proyecto no tiene pruebas automatizadas; no valida el comportamiento de las pantallas ni la lógica de juego.

## Estructura

- `GEOPOLITIK/src/main/java/`: aplicación JavaFX, controladores, acceso SQLite y lógica.
- `GEOPOLITIK/src/main/resources/com/msservices/geopolitik/views/`: vistas FXML.
- `GEOPOLITIK/src/main/resources/com/msservices/geopolitik/styles/`: estilos CSS.
- `GEOPOLITIK/db/middleeastdb.db`: base de datos del juego.
- `GEOPOLITIK/data/`, `GEOPOLITIK/img/`: datos auxiliares e imágenes.
- `GEOPOLITIK/docs/`: documentación técnica, diplomacia y pendientes conocidos.
- `matchs/match.json`: datos de la partida, en la raíz del repositorio.

El arranque pasa por `App`, que invoca `loadGlobalVariables.load()` para cargar la base, la partida, el mapa, imágenes, banderas, armas y acciones de combate. Las vistas se crean con FXML y sus controladores obtienen los datos de las consultas o de los cargadores estáticos.

## Idiomas

La interfaz está únicamente en español. La localización a otros idiomas quedó aplazada: se retiraron los paquetes `i18n` y los textos se escriben directamente en las vistas FXML y en los controladores. Los formatos numéricos se mantienen en español mediante `functions/formatFunctions.java`.

Cuando se retome la traducción habrá que volver a extraer esos textos a recursos por idioma.

## Documentación adicional

- [`GEOPOLITIK/docs/game-structure.yaml`](GEOPOLITIK/docs/game-structure.yaml): capas, consultas, esquema y relaciones del código.
- [`GEOPOLITIK/docs/diplomacia-es.md`](GEOPOLITIK/docs/diplomacia-es.md): estado y pendientes de diplomacia, en español.
- [`GEOPOLITIK/docs/diplomacia.md`](GEOPOLITIK/docs/diplomacia.md): documentación técnica ampliada de diplomacia, en inglés.
- [`GEOPOLITIK/docs/pendientes.md`](GEOPOLITIK/docs/pendientes.md): resumen en español de lo que falta y de los límites conocidos.

## Estado y limitaciones

La aplicación es un prototipo funcional en varias pantallas, no un juego completo. La base de datos se consulta, pero el código Java no persiste el estado de la partida. Algunas acciones visibles son prototipos o están desconectadas de la lógica del juego. Consulta [`GEOPOLITIK/docs/pendientes.md`](GEOPOLITIK/docs/pendientes.md) antes de asumir que una opción de interfaz está implementada.
