"""Generate a country's province map (PNG) and its colour list (JSON) for the game.

Each province gets a flat colour that stays unique after the game's 32-step
quantisation, with white borders, a transparent background and no anti-aliasing.
Province numbers are computed exactly like provinceMap.java / loadMap.java: rows
are scanned from the top-left corner, each channel is rounded down to a step of
32, and colours are numbered in order of first appearance.

Usage (from GEOPOLITIK/):
    python tools/province-maps/gen_province_map.py <boundaries.geojson> <names.json> \
        img/maps/provinces/<country>.png data/<country>_provinces_list.json

<names.json> maps each GeoJSON "shapeName" to the province name stored in the
Provinces table, so a click on the map can open that province's window.
Requires Pillow (pip install pillow).
"""
import colorsys
import json
import math
import sys

from PIL import Image, ImageDraw

COLOR_PRECISION = 32
WIDTH = 1000
MARGIN = 12
NEIGHBOUR_DISTANCE = 260
BORDER = (255, 255, 255, 255)
SOURCE = "Province borders: geoBoundaries (ADM1), © OpenStreetMap contributors, ODbL 1.0"


def quantize(rgb):
    return tuple(c // COLOR_PRECISION * COLOR_PRECISION for c in rgb[:3])


def palette(count):
    """Pastel colours in the main map's style, unique after quantisation."""
    used = {quantize(BORDER), (0, 0, 0)}
    colours = []
    for sat, val in [(0.55, 0.92), (0.45, 0.80), (0.65, 0.70), (0.35, 0.95), (0.70, 0.88)]:
        for i in range(24):
            r, g, b = colorsys.hsv_to_rgb(i / 24, sat, val)
            rgb = (round(r * 255), round(g * 255), round(b * 255))
            if quantize(rgb) not in used:
                used.add(quantize(rgb))
                colours.append(rgb)
    if len(colours) < count:
        sys.exit(f"Only {len(colours)} distinct colours available for {count} provinces")
    return colours


def colour_distance(a, b):
    ha = colorsys.rgb_to_hsv(*[c / 255 for c in a])
    hb = colorsys.rgb_to_hsv(*[c / 255 for c in b])
    dh = min(abs(ha[0] - hb[0]), 1 - abs(ha[0] - hb[0]))
    return dh * 3 + abs(ha[1] - hb[1]) + abs(ha[2] - hb[2])


def load_provinces(geojson_path, names):
    data = json.load(open(geojson_path, encoding="utf-8"))
    provinces = {}
    missing = set()
    for feature in data["features"]:
        shape_name = feature["properties"]["shapeName"]
        if shape_name not in names:
            missing.add(shape_name)
            continue
        geom = feature["geometry"]
        polygons = [geom["coordinates"]] if geom["type"] == "Polygon" else geom["coordinates"]
        # Outer rings only: ADM1 provinces tile the country, so holes are filled by neighbours.
        provinces.setdefault(names[shape_name], []).extend(p[0] for p in polygons)
    if missing:
        sys.exit("Add these shapeName values to the names file: " + ", ".join(sorted(missing)))
    return provinces


def main(geojson_path, names_path, png_path, json_path):
    names = json.load(open(names_path, encoding="utf-8"))
    provinces = load_provinces(geojson_path, names)

    lons = [lon for rings in provinces.values() for ring in rings for lon, _ in ring]
    lats = [lat for rings in provinces.values() for ring in rings for _, lat in ring]
    lon0, lat_max = min(lons), max(lats)
    kx = math.cos(math.radians((min(lats) + lat_max) / 2))
    scale = (WIDTH - 2 * MARGIN) / ((max(lons) - lon0) * kx)
    height = round((lat_max - min(lats)) * scale) + 2 * MARGIN

    def project(ring):
        return [(MARGIN + (lon - lon0) * kx * scale, MARGIN + (lat_max - lat) * scale) for lon, lat in ring]

    projected = {name: [project(r) for r in rings] for name, rings in provinces.items()}
    centroids = {}
    for name, rings in projected.items():
        points = max(rings, key=len)
        centroids[name] = (sum(x for x, _ in points) / len(points), sum(y for _, y in points) / len(points))

    # Greedy assignment, largest provinces first: nearby provinces get colours that look different.
    colours = palette(len(projected))
    assigned = {}
    for name in sorted(projected, key=lambda n: -len(max(projected[n], key=len))):
        near = [assigned[o] for o in assigned if math.dist(centroids[name], centroids[o]) < NEIGHBOUR_DISTANCE]
        assigned[name] = max((c for c in colours if c not in assigned.values()),
                             key=lambda c: min((colour_distance(c, n) for n in near), default=9))

    img = Image.new("RGBA", (WIDTH, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    for name, rings in projected.items():
        for ring in rings:
            if len(ring) >= 3:
                draw.polygon(ring, fill=assigned[name] + (255,))
    for rings in projected.values():
        for ring in rings:
            if len(ring) >= 2:
                draw.line(ring + [ring[0]], fill=BORDER, width=2)
    img.save(png_path)

    pixels = img.load()
    ids = {}
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = pixels[x, y]
            ids.setdefault(quantize((r, g, b)) if a else (0, 0, 0), len(ids) + 1)

    entries = []
    for name in sorted(assigned, key=str.lower):
        key = quantize(assigned[name])
        if key not in ids:
            sys.exit(f"{name} is too small to appear on the map")
        entries.append({"name": name, "value": ids[key]})

    with open(json_path, "w", encoding="utf-8", newline="\n") as out:
        out.write("{\n")
        out.write(f'  "source": "{SOURCE}",\n')
        out.write('  "list": [\n')
        out.write(",\n".join(f'    {{ "name": "{e["name"]}", "value": {e["value"]} }}' for e in entries))
        out.write("\n  ]\n}\n")
    print(f"{png_path}: {img.width}x{img.height}, {len(entries)} provinces")
    print(f"{json_path}: written")


if __name__ == "__main__":
    if len(sys.argv) != 5:
        sys.exit(__doc__)
    main(*sys.argv[1:5])
