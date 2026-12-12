# Estado del proyecto y trabajo pendiente

Este resumen refleja el código y los datos del repositorio; distingue las pantallas existentes de las funciones que realmente modifican el estado del juego. La documentación detallada de arquitectura está en [`game-structure.yaml`](game-structure.yaml) y la de diplomacia en [`diplomacia.md`](diplomacia.md).

## Limitaciones transversales

- **No hay persistencia de partida desde Java.** Las consultas existentes leen SQLite; compras, cambios diplomáticos y otras acciones no se guardan en la base de datos.
- **La nación del jugador está fijada por código como id `11` (Israel)** en varios controladores. No se resuelve desde `match.json`.
- **El estado temporal no se guarda entre ejecuciones.** La investigación y parte de la lógica de juego viven en memoria.
- **No hay pruebas automatizadas del proyecto.** `mvn verify` compila, pero no valida el comportamiento de las pantallas ni la lógica de juego.
- **La interfaz está únicamente en español.** La localización a otros idiomas quedó aplazada; los textos viven directamente en las vistas FXML y en los controladores, y los formatos numéricos se mantienen en español.

## Funciones visibles que todavía son parciales

- **Mercado de armas:** el catálogo, el carrito y la vista de confirmación funcionan, pero al confirmar se avisa de que la compra no está disponible: no descuenta dinero ni añade armas al estado persistente.
- **Mercado negro:** el botón existe y abre un aviso; no hay catálogo, precios ni lógica de compra encubierta.
- **Diplomacia:** «Status quo» ya resume aliado, enemigo y conflicto activo, y «Últimos sucesos» se alimenta de tratados y sanciones reales. Las acciones (declaración de guerra, cancelación de alianzas, firma de tratados, ultimátum) siguen sin actualizar relaciones ni calcular probabilidades.
- **Noticias:** la pantalla lee ya de `LastEvents` y navega por fechas. La tabla está vacía, así que se muestra un estado vacío hasta que exista un sistema de turnos que genere eventos.
- **Naciones Unidas:** la lista de resoluciones resume tratados, sanciones y conflictos reales, y cada fila abre su pantalla. La Asamblea General y el Consejo de Seguridad no permiten presentar ni votar resoluciones.
- **Reportes militares y Cuartel General:** muestran fuerzas, instalaciones, provincias y bajas reales de la base de datos por provincia y por conflicto activo. No hay simulación de nuevos combates.
- **Combate:** fijar objetivos funciona; «Al ataque» avisa de que la resolución de daños y bajas todavía no está conectada a la base de datos.
- **Investigación:** el progreso vive en memoria; `CountryImprovements` está vacío y no hay flujo que lo persista.
- **Producción:** la pantalla es una carcasa; no altera existencias ni consume recursos.
- **Turnos:** no existe sistema de turnos. El botón «Ejecutar» está deshabilitado y explica el motivo en un tooltip.
- **Espionaje:** existen tablas de datos, pero no hay consultas ni flujo de interfaz conectado.

## Cambios de esta iteración

- Corregida la población y el área del país: las subconsultas evitan que el `JOIN` con recursos multiplique las filas de provincias.
- Corregido el clic del mapa: la coordenada se traduce de la vista escalada a la rejilla real de la imagen y se valida antes de consultar.
- Nuevas ventanas **Provincias** (desde el panel lateral) y **Mundo > Países** (listado de países con bandera, gobierno y búsqueda), que abren las fichas existentes.
- Menús vacíos completados (`Partida > Salir`, `Ministro de economía`, `Ayuda > Guía rápida/Acerca de`, `Mundo > Países`); `Trucos` queda deshabilitado explícitamente.
- Añadidos estilos compartidos reutilizables a `theme.css` (filas, tarjetas, moral, listas vacías) y `theme.css` a las vistas de combate.
- Aviso explícito en lugar de acciones silenciosas: compra, mercado negro, ataque, Asamblea General y «Ejecutar».

## Problemas técnicos conocidos

- `transactionView.fxml` no forma parte de ningún flujo y su controlador está vacío; sus textos no se muestran en ninguna pantalla.
- Las rutas relativas de base de datos, imágenes y JSON hacen obligatorio iniciar desde `GEOPOLITIK/`.
- El archivo de partida contiene campos que el modelo `Match` no representa; Gson los descarta silenciosamente.
- El esquema contiene vistas y tablas sin consumidores y algunas inconsistencias históricas. Consultar el esquema real antes de modificar SQL.

## Próximos pasos recomendados

1. Definir un modelo de guardado y transacciones (incluidas reglas de saldo y cantidades) antes de conectar compras o diplomacia a SQLite.
2. Sustituir el id fijo del jugador por la nación seleccionada en la partida.
3. Completar cada flujo con validación, persistencia y estados de error, o marcarlo explícitamente como no disponible en la interfaz.
4. Añadir pruebas de consultas y lógica de dominio; mantener la compilación Maven como verificación mínima.
5. Decidir si se necesita más de un idioma y traducir también los datos de contenido, no solo las etiquetas de interfaz.
