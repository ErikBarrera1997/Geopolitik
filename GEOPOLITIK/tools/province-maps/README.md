# Mapas de provincias

Un solo script genera el mapa de provincias de cualquier país para la ventana del país. No hay que crear archivos ni tocar código Java por país.

Por cada país, el script:

1. Descarga los límites de sus provincias de [geoBoundaries](https://www.geoboundaries.org).
2. Empareja cada provincia con la tabla `Provinces` de `db/middleeastdb.db`. Ignora acentos, el orden de las palabras y las diferencias entre inglés y español (North Khorasan → Jorasán del Norte).
3. Escribe `img/maps/provinces/<pais>.png`, con un color por provincia, y `data/<pais>_provinces_list.json`, con el número de cada color calculado igual que `provinceMap.java`.
4. Registra el mapa en `data/province_maps.json`, que es lo que lee el juego.

## Uso

Desde `GEOPOLITIK/` (requiere Pillow: `pip install pillow`):

```bash
python tools/province-maps/gen_province_map.py lebanon --check   # solo revisa los nombres
python tools/province-maps/gen_province_map.py lebanon           # genera y registra el mapa
python tools/province-maps/gen_province_map.py iran lebanon      # varios países
python tools/province-maps/gen_province_map.py --all             # todos los de la lista
```

Los países salen de `data/middle_east_list.json`, la misma lista que usa el mapa principal. El script usa de cada país:

- `name`: en minúsculas y con `_` es el nombre que recibe el script (`Saudi Arabia` → `saudi_arabia`).
- `id_country`: su id en la base. Sin él, el script ignora el país.
- `iso3`: código para descargar sus fronteras.
- `names` (opcional): nombres de provincias que no coinciden con la base.

`value` es el color del país en el mapa principal y solo lo usa el juego.

## Si un nombre no coincide

`--check` muestra cada provincia del mapa y con cuál de la base se emparejó:

- `NOT IN DATABASE`: no se encontró en la base.
- "In the database but not matched": provincias de la base que no se emparejaron con el mapa.

Para corregirlo, agrega el nombre en `names` del país en `data/middle_east_list.json`, con el nombre del mapa a la izquierda y el exacto de `Provinces` a la derecha:

```json
{ "name": "Kuwait", "value": 118, "id_country": 13, "iso3": "KWT", "names": {
  "Al Asimah": "Kuwait City"
} }
```

`names` también sirve para dar nombre en español a provincias que no existen en la base. Esas provincias salen en el mapa con "(sin datos)" y no abren ventana.

Si el mapa tiene provincias nuevas que en la base siguen siendo parte de otra, ponles a todas las partes el mismo nombre de la base. El script las pinta como una sola provincia, sin borde interior. Por ejemplo, en Yemen la ciudad de Saná y la gobernación que la rodea forman "Saná". Como en `names` cada nombre de la base solo se empareja una vez, hay que escribir todas las partes, incluida la original.

Si la base usa otra división que la del mapa, cambia el nivel con `"adm": "ADM2"`.

## Licencia

Los límites de geoBoundaries salen de OpenStreetMap (ODbL 1.0). Cada JSON generado incluye el crédito "© OpenStreetMap contributors" en su campo `source`. Hay que mantenerlo.
