"""Generate the province maps shown in the country window.

For each country of data/middle_east_list.json (the same list the main map
uses) it downloads the province borders
from geoBoundaries, matches every province with the Provinces table of the
game database, and writes:
  img/maps/provinces/<country>.png        one flat colour per province
  data/<country>_provinces_list.json      colour number -> province name
  data/province_maps.json                 registers the map so the game loads it

Province numbers are computed exactly like provinceMap.java / loadMap.java: rows
are scanned from the top-left corner, each channel is rounded down to a step of
32, and colours are numbered in order of first appearance.

Usage (from GEOPOLITIK/, requires Pillow: pip install pillow):
    python tools/province-maps/gen_province_map.py <country> [<country> ...]
    python tools/province-maps/gen_province_map.py --all
    python tools/province-maps/gen_province_map.py <country> --check
    python tools/province-maps/gen_province_map.py <country> --geojson <file>

--check only prints how the provinces were matched with the database.
--geojson uses a local boundaries file instead of downloading it.
"""
import argparse
import colorsys
import difflib
import json
import math
import os
import re
import sqlite3
import sys
import tempfile
import unicodedata
import urllib.request

from PIL import Image, ImageDraw

COUNTRIES_FILE = "data/middle_east_list.json"
DATABASE = "db/middleeastdb.db"
REGISTRY = "data/province_maps.json"
API_URL = "https://www.geoboundaries.org/api/current/gbOpen/{iso3}/{adm}/"
CACHE_DIR = os.path.join(tempfile.gettempdir(), "geopolitik-boundaries")
SOURCE = "Province borders: geoBoundaries ({adm}), © OpenStreetMap contributors, ODbL 1.0"

COLOR_PRECISION = 32
WIDTH = 1000
MARGIN = 12
NEIGHBOUR_DISTANCE = 260
MATCH_THRESHOLD = 0.8
BORDER = (255, 255, 255, 255)
GENERIC_WORDS = {"province", "provincia", "governorate", "gobernacion", "region", "district", "distrito",
                 "state", "estado", "of", "de", "del", "la", "el", "al", "and", "y"}
DIRECTIONS = {"north": "norte", "northern": "norte", "south": "sur", "southern": "sur",
              "east": "oriental", "eastern": "oriental", "west": "occidental", "western": "occidental"}
TRANSLITERATIONS = [("kh", "j"), ("dj", "y"), ("j", "y"), ("sh", "s"), ("ou", "u"), ("w", "u"),
                    ("q", "k"), ("c", "k"), ("z", "s"), ("ee", "i"), ("ie", "i")]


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


def simplify(name):
    """Comparable form of a name: no accents or generic words, English and Spanish
    spellings folded together (North Khorasan / Jorasán del Norte), word order ignored."""
    text = unicodedata.normalize("NFKD", name).encode("ascii", "ignore").decode().lower()
    words = []
    for word in re.findall(r"[a-z]+", text):
        if word in GENERIC_WORDS:
            continue
        word = DIRECTIONS.get(word, word)
        for old, new in TRANSLITERATIONS:
            word = word.replace(old, new)
        words.append(word)
    return "".join(sorted(words))


def load_countries():
    """Countries of the main map's list that exist in the database, by key ("Saudi Arabia" -> saudi_arabia)."""
    if not os.path.exists(COUNTRIES_FILE):
        sys.exit(f"{COUNTRIES_FILE} not found: run the script from GEOPOLITIK/")
    entries = json.load(open(COUNTRIES_FILE, encoding="utf-8"))["list"]
    return {e["name"].lower().replace(" ", "_"): e for e in entries if "id_country" in e}


def load_boundaries(country, adm, geojson_path):
    if geojson_path:
        return json.load(open(geojson_path, encoding="utf-8"))
    os.makedirs(CACHE_DIR, exist_ok=True)
    cached = os.path.join(CACHE_DIR, f"{country['iso3']}_{adm}.geojson")
    if not os.path.exists(cached):
        headers = {"User-Agent": "geopolitik-province-maps"}
        api = urllib.request.Request(API_URL.format(iso3=country["iso3"], adm=adm), headers=headers)
        with urllib.request.urlopen(api, timeout=60) as response:
            url = json.load(response)["simplifiedGeometryGeoJSON"]
        with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=120) as response:
            data = response.read()
        with open(cached, "wb") as out:
            out.write(data)
    return json.load(open(cached, encoding="utf-8"))


def database_provinces(country_id):
    if not os.path.exists(DATABASE):
        sys.exit(f"{DATABASE} not found: run the script from GEOPOLITIK/")
    with sqlite3.connect(f"file:{DATABASE}?mode=ro", uri=True) as db:
        return [row[0] for row in db.execute("SELECT name FROM Provinces WHERE id_country = ?", (country_id,))]


def match_names(shape_names, db_names, overrides):
    """Returns shapeName -> name shown in the game. Names fixed in middle_east_list.json
    win; the rest are matched with the database by similarity, one to one."""
    matched = {s: overrides[s] for s in shape_names if s in overrides}
    free_shapes = [s for s in shape_names if s not in matched]
    free_db = [d for d in db_names if d not in matched.values()]
    pairs = sorted(((difflib.SequenceMatcher(None, simplify(s), simplify(d)).ratio(), s, d)
                    for s in free_shapes for d in free_db), reverse=True)
    for score, shape, name in pairs:
        if score >= MATCH_THRESHOLD and shape not in matched and name not in matched.values():
            matched[shape] = name
    return matched


def report(country_name, shape_names, names, db_names, overrides):
    print(f"\n{country_name}: {len(shape_names)} provinces on the map, {len(db_names)} in the database")
    for shape in sorted(shape_names):
        if shape in overrides:
            how = "fixed in middle_east_list.json"
        elif shape in names:
            how = "matched"
        else:
            how = "NOT IN DATABASE"
        print(f"  {shape:35} -> {names.get(shape, shape):35} {how}")
    missing = sorted(set(db_names) - set(names.values()))
    if missing:
        print("  In the database but not matched with the map: " + ", ".join(missing))
        print("  Add them to \"names\" in middle_east_list.json (\"<shapeName>\": \"<name in Provinces>\").")


def draw_map(provinces, merged):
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
    # "Nearby" grows with the provinces' size, so countries with few large provinces also get contrast.
    area = sum(abs(sum(x0 * y1 - x1 * y0 for (x0, y0), (x1, y1) in zip(ring, ring[1:] + ring[:1]))) / 2
               for rings in projected.values() for ring in rings)
    neighbour_distance = max(NEIGHBOUR_DISTANCE, 1.5 * math.sqrt(area / len(projected)))
    colours = palette(len(projected))
    assigned = {}
    for name in sorted(projected, key=lambda n: -len(max(projected[n], key=len))):
        near = [assigned[o] for o in assigned if math.dist(centroids[name], centroids[o]) < neighbour_distance]
        assigned[name] = max((c for c in colours if c not in assigned.values()),
                             key=lambda c: min((colour_distance(c, n) for n in near), default=9))

    img = Image.new("RGBA", (WIDTH, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    for name, rings in projected.items():
        for ring in rings:
            if len(ring) >= 3:
                draw.polygon(ring, fill=assigned[name] + (255,))
    fills = img.copy()
    for rings in projected.values():
        for ring in rings:
            if len(ring) >= 2:
                draw.line(ring + [ring[0]], fill=BORDER, width=2)
    if merged:
        erase_inner_borders(img, fills, {assigned[name] + (255,) for name in merged})
    return img, assigned


def erase_inner_borders(img, fills, merged_colours, radius=2):
    """Removes the border lines drawn inside a province made of several shapes
    (e.g. a recent governorate joined to the one it was split from)."""
    pixels, fill_pixels = img.load(), fills.load()
    for y in range(img.height):
        for x in range(img.width):
            if pixels[x, y] != BORDER:
                continue
            around = {fill_pixels[i, j]
                      for j in range(max(0, y - radius), min(img.height, y + radius + 1))
                      for i in range(max(0, x - radius), min(img.width, x + radius + 1))}
            if len(around) == 1 and next(iter(around)) in merged_colours:
                pixels[x, y] = next(iter(around))


def colour_numbers(img):
    """Same numbering as provinceMap.java."""
    pixels = img.load()
    ids = {}
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = pixels[x, y]
            ids.setdefault(quantize((r, g, b)) if a else (0, 0, 0), len(ids) + 1)
    return ids


def write_list(path, adm, entries):
    with open(path, "w", encoding="utf-8", newline="\n") as out:
        out.write("{\n")
        out.write(f'  "source": "{SOURCE.format(adm=adm)}",\n')
        out.write('  "list": [\n')
        out.write(",\n".join(f'    {{ "name": "{e["name"]}", "value": {e["value"]} }}' for e in entries))
        out.write("\n  ]\n}\n")


def register(country_id, image_path, list_path):
    maps = []
    if os.path.exists(REGISTRY):
        maps = [m for m in json.load(open(REGISTRY, encoding="utf-8"))["maps"] if m["country"] != country_id]
    maps.append({"country": country_id, "image": image_path, "list": list_path})
    with open(REGISTRY, "w", encoding="utf-8", newline="\n") as out:
        out.write('{\n  "maps": [\n')
        out.write(",\n".join(f'    {{ "country": {m["country"]}, "image": "{m["image"]}", "list": "{m["list"]}" }}'
                             for m in sorted(maps, key=lambda m: m["country"])))
        out.write("\n  ]\n}\n")


def generate(key, country, check_only, geojson_path):
    adm = country.get("adm", "ADM1")
    overrides = country.get("names", {})
    features = load_boundaries(country, adm, geojson_path)["features"]
    shape_names = sorted({f["properties"]["shapeName"] for f in features})
    db_names = database_provinces(country["id_country"])
    names = match_names(shape_names, db_names, overrides)
    report(key, shape_names, names, db_names, overrides)
    if check_only:
        return

    provinces = {}
    for feature in features:
        shape = feature["properties"]["shapeName"]
        geom = feature["geometry"]
        polygons = [geom["coordinates"]] if geom["type"] == "Polygon" else geom["coordinates"]
        # Outer rings only: ADM1 provinces tile the country, so holes are filled by neighbours.
        provinces.setdefault(names.get(shape, shape), []).extend(p[0] for p in polygons)
    merged = {name for name in provinces if sum(names.get(s, s) == name for s in shape_names) > 1}

    img, assigned = draw_map(provinces, merged)
    ids = colour_numbers(img)
    entries = []
    for name in sorted(assigned, key=str.lower):
        colour = quantize(assigned[name])
        if colour not in ids:
            sys.exit(f"{name} is too small to appear on the map")
        entries.append({"name": name, "value": ids[colour]})

    image_path = f"img/maps/provinces/{key}.png"
    list_path = f"data/{key}_provinces_list.json"
    os.makedirs(os.path.dirname(image_path), exist_ok=True)
    img.save(image_path)
    write_list(list_path, adm, entries)
    register(country["id_country"], image_path, list_path)
    print(f"  -> {image_path} ({img.width}x{img.height}), {list_path}, registered in {REGISTRY}")


def main():
    parser = argparse.ArgumentParser(description="Generate the province maps of the country window.")
    parser.add_argument("countries", nargs="*", help="keys from middle_east_list.json, e.g. iran")
    parser.add_argument("--all", action="store_true", help="every country in middle_east_list.json")
    parser.add_argument("--check", action="store_true", help="only show how provinces are matched")
    parser.add_argument("--geojson", help="local boundaries file (one country only)")
    args = parser.parse_args()

    countries = load_countries()
    keys = list(countries) if args.all else args.countries
    if not keys:
        parser.error("name a country from middle_east_list.json or use --all")
    if args.geojson and len(keys) != 1:
        parser.error("--geojson works with a single country")
    unknown = [k for k in keys if k not in countries]
    if unknown:
        parser.error("not in middle_east_list.json: " + ", ".join(unknown))
    for key in keys:
        generate(key, countries[key], args.check, args.geojson)


if __name__ == "__main__":
    main()
