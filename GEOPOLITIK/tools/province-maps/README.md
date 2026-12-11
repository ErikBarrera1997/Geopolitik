# Mapas de provincias

Genera el mapa de provincias de un país (`img/maps/provinces/<pais>.png`) y su lista de colores (`data/<pais>_provinces_list.json`), que usa `functions/provinceMapFunctions` en la ventana del país.

El script pinta cada provincia de un color plano, con bordes blancos y sin suavizado, y calcula el número de cada provincia igual que `provinceMap.java`. No hace falta sacar los números con `print`, y si se cambia algo, basta con volver a correrlo.

## Agregar un país

1. Descarga los límites de sus provincias (ADM1) de [geoBoundaries](https://www.geoboundaries.org): `https://www.geoboundaries.org/api/current/gbOpen/<ISO3>/ADM1/` devuelve el enlace `simplifiedGeometryGeoJSON`. No se sube al repo.
2. Crea `tools/province-maps/<pais>_names.json`, que relaciona cada `shapeName` del GeoJSON con el nombre exacto de la tabla `Provinces`. Mira `iran_names.json`. Si falta algún `shapeName`, el script dice cuál.
3. Desde `GEOPOLITIK/` (requiere Pillow: `pip install pillow`):

   ```bash
   python tools/province-maps/gen_province_map.py <limites.geojson> tools/province-maps/<pais>_names.json img/maps/provinces/<pais>.png data/<pais>_provinces_list.json
   ```

4. Registra el país en `MAP_FILES` de `provinceMapFunctions.java` con su `id_country`.

Las provincias del mapa que no existen en la tabla `Provinces` muestran su nombre con "(sin datos)" y no abren ventana.

## Licencia

Los límites de geoBoundaries salen de OpenStreetMap (ODbL 1.0). Cada JSON generado incluye el crédito "© OpenStreetMap contributors" en su campo `source`. Hay que mantenerlo.
