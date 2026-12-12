# Diplomacia: estado e integración

Esta guía resume en español lo que está conectado actualmente en las ventanas diplomáticas. Los nombres de tablas, clases, campos y métodos se conservan tal como aparecen en el código. La descripción técnica más extensa en inglés sigue disponible en [`diplomacia.md`](diplomacia.md).

## Ventanas y flujo

| Pantalla | Vista | Controlador | Estado |
|---|---|---|---|
| Diplomacia | `views/diplomacyViews/diplomacyView.fxml` | `diplomacyCountryController` | Muestra relaciones y acciones disponibles |
| Acciones diplomáticas | `diplomacyActions.fxml` | `diplomacyActionsController` | Muestra acciones según aliado/enemigo |
| Tratado/acción | `tradeView.fxml` | `treatyController` | Cambia el diseño según la acción elegida |
| Declaración de guerra | `warDeclarationView.fxml` | `warDeclarationController` | Maqueta sin declaración conectada |
| Cancelar alianza | `cancelTreaty.fxml` | `cancelTreatyController` | Maqueta sin cambios persistidos |
| Relaciones de un país | `countryDiplomacyView.fxml` | `RelacionesController` | Muestra relaciones del país consultado |
| Confirmación de transacción | `transactionView.fxml` | `transactionController` | Vista sin flujo ni lógica conectados |

Flujo principal:

```text
Menú principal → Diplomacia
  ├─ seleccionar aliado → acciones de aliado → cancelar alianza (solo maqueta)
  ├─ seleccionar enemigo → acciones de enemigo → declarar guerra (solo maqueta)
  └─ seleccionar acción diplomática → tradeView (solo maqueta)

Vista de país → Diplomacia → relaciones de ese país
```

Las ventanas se cargan como modales. Los datos se pasan a cada controlador mediante setters después de `FXMLLoader.load()`.

## Datos y código conectado

- `diplomacyQueries.getCountryDiplomacyStatus(id)` lee `CountryDiplomacyStatus` y los nombres de países en `Countries`.
- `RelacionesController` representa aliados, enemigos, países en guerra, paz, neutralidad, vasallaje, acuerdos comerciales y alianzas militares.
- `countryResourceQueries.getCountryResources(id)` proporciona recursos para la pantalla de acuerdo comercial.
- `countryQueries.getCountryMoney(id)` proporciona el saldo mostrado en la acción de apoyo económico.
- Las consultas reciben la conexión de `DatabaseConnection`; su inicialización ocurre durante `loadGlobalVariables.load()`.

La nación del jugador se mantiene fijada al id `11` (Israel). Varias acciones construyen las filas dinámicamente en `VBox` mediante el patrón `buildRow`; las vistas FXML definen principalmente contenedores vacíos.

## Comportamiento de `tradeView`

`treatyController.setCountryData(sourceId, targetId, actionName)` adapta la visibilidad de los paneles:

- **Acuerdo comercial:** lista recursos, permite seleccionar uno e introducir un porcentaje.
- **Apoyo económico:** muestra el saldo y un campo de cantidad.
- **Apoyo militar / ultimátum:** muestra contenedores que actualmente no reciben datos.
- **Pacto de no agresión, alianza militar y acceso aéreo:** muestran la probabilidad, que todavía no se calcula.

El nombre visible de la acción es también el valor que identifica el comportamiento del botón, así que al cambiar esos textos hay que mantener los mismos literales en `diplomacyView.fxml` y `treatyController`.

## Pendiente en diplomacia

- `openTradeView` sigue enviando `(11, 11, actionName)`: el país seleccionado no se propaga como destino.
- No se insertan, actualizan ni borran relaciones o acuerdos en SQLite.
- `signTreatyButton`, `declareWarButton` y `acceptButton` no completan las acciones de negocio.
- El selector de *casus belli*, los eventos recientes, apoyo militar y ultimátums carecen de datos conectados.
- No se valida que el apoyo económico solicitado esté dentro del saldo.
- `DiplomacyRate` y las tablas `NonAgressionAgreement`, `ComercialAgreement` e `InternationalComunity` no están integradas.
- `tradeController` y `transactionController` son clases vacías; la vista `transactionView.fxml` no forma parte de ningún flujo.
- La pantalla de relaciones de un país no permite abrir el diálogo de acciones diplomáticas.

## Límites generales

La base se consulta, pero las acciones diplomáticas no persisten. Además, el estado del jugador usa el id fijo `11`. La lista completa de pendientes del juego está en [`pendientes.md`](pendientes.md); antes de cambiar SQL, consulta el esquema real de `db/middleeastdb.db`.
