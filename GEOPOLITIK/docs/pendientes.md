# Estado del proyecto y trabajo pendiente

Este resumen refleja el código y los datos del repositorio; distingue las pantallas existentes de las funciones que realmente modifican el estado del juego. La documentación detallada de arquitectura está en [`game-structure.yaml`](game-structure.yaml) y la de diplomacia en [`diplomacia.md`](diplomacia.md).

## Limitaciones transversales

- **No hay persistencia de partida desde Java.** Las consultas existentes leen SQLite; compras, cambios diplomáticos y otras acciones no se guardan en la base de datos.
- **La nación del jugador está fijada por código como id `11` (Israel)** en varios controladores. No se resuelve desde `match.json`.
- **El estado temporal no se guarda entre ejecuciones.** La investigación y parte de la lógica de juego viven en memoria.
- **No hay pruebas automatizadas del proyecto.** `mvn verify` compila, pero no valida el comportamiento de las pantallas ni la lógica de juego.
- **La interfaz ofrece español e inglés** con selector persistente y formatos numéricos localizados. Se traducen etiquetas y catálogos visibles conocidos; los nombres propios se conservan y el contenido nuevo de SQLite/JSON sin equivalencia aparece en el idioma de origen.

## Funciones visibles que todavía son parciales

- **Mercado de armas:** la compra confirma/cierra la ventana, pero no descuenta dinero ni añade armas al estado persistente.
- **Diplomacia:** varias acciones solo abren pantallas; la declaración de guerra, cancelación de alianzas y firma de tratados no actualizan relaciones. La probabilidad de éxito no se calcula, y las listas de eventos, casus belli y apoyo militar/ultimátum no tienen datos conectados.
- **Noticias:** la pantalla no tiene una fuente de eventos conectada.
- **Naciones Unidas:** la vista es una carcasa estática; no hay consultas ni resoluciones funcionales.
- **Investigación:** el progreso vive en memoria; `CountryImprovements` está vacío y no hay flujo que lo persista.
- **Producción y combate:** partes de la experiencia están simuladas o dependen de estado local; revisar sus controladores antes de asumir que alteran datos duraderos.
- **Espionaje:** existen tablas de datos, pero no hay consultas ni flujo de interfaz conectado.

## Problemas técnicos conocidos

- `transactionView.fxml` no forma parte de ningún flujo y su controlador está vacío; por tanto, traducir su texto no implementa la confirmación de transacciones.
- Las rutas relativas de base de datos, imágenes y JSON hacen obligatorio iniciar desde `GEOPOLITIK/`.
- El archivo de partida contiene campos que el modelo `Match` no representa; Gson los descarta silenciosamente.
- El esquema contiene vistas y tablas sin consumidores y algunas inconsistencias históricas. Consultar el esquema real antes de modificar SQL.

## Próximos pasos recomendados

1. Definir un modelo de guardado y transacciones (incluidas reglas de saldo y cantidades) antes de conectar compras o diplomacia a SQLite.
2. Sustituir el id fijo del jugador por la nación seleccionada en la partida.
3. Completar cada flujo con validación, persistencia y estados de error, o marcarlo explícitamente como no disponible en la interfaz.
4. Añadir pruebas de consultas y lógica de dominio; mantener la compilación Maven como verificación mínima.
5. Decidir si se necesita más de un idioma y traducir también los datos de contenido, no solo las etiquetas de interfaz.
