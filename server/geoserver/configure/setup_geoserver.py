#!/usr/bin/env python3
# =============================================================================
# setup_geoserver.py
# Auto-configure GeoServer via REST API after startup:
#   1. Create a Workspace
#   2. Create a PostGIS DataStore (pointing to the 'db' container)
#   3. Publish each table as a GeoServer Layer (FeatureType)
#   4. Create SLD styles (gray polygon + categorized points by land-cover type)
#   5. Assign styles as the default for each layer
#
# This script is run once by the 'geoserver-config' Docker service and exits.
# =============================================================================

import time
import sys
import json
import urllib.request
import urllib.error
import base64

# ── Configuration ─────────────────────────────────────────────────────────────
GEOSERVER_URL       = "http://geoserver:8080/geoserver"
GEOSERVER_USER      = "admin"
GEOSERVER_PASSWORD  = "geoserver"

WORKSPACE_NAME      = "jobtest_workspace"
DATASTORE_NAME      = "jobtest_postgis_store"

# PostGIS connection parameters
# 'db' is the hostname of the PostGIS service inside the Docker network
PG_HOST     = "db"
PG_PORT     = "5432"
PG_DATABASE = "jobtest_gis_db"
PG_USER     = "jobtest_gis_db_user"
PG_PASSWORD = "123321"
PG_SCHEMA   = "public"

# List of tables to publish as GeoServer layers
# Format: {"name": "layer_name", "title": "Human Readable Title", "srs": "EPSG:4326",
#           "style": "style_name_to_assign_as_default"}
LAYERS = [
    {
        "name":  "desa_kalimantan",
        "title": "Desa Kalimantan (Polygon)",
        "srs":   "EPSG:4326",
        "style": "karyamas_desa_polygon",
    },
    {
        "name":  "random_point",
        "title": "Sebaran Titik Tutupan Lahan",
        "srs":   "EPSG:4326",
        "style": "karyamas_random_point",
    },
]

# Health check settings
HEALTH_CHECK_MAX_RETRIES = 30   # Max number of retries
HEALTH_CHECK_INTERVAL_S  = 10  # Seconds between retries

# ── Land-cover color palette ───────────────────────────────────────────────────
# Must match the LEGENDA_COLORS in web-gis/src/lib/legenda-colors.ts
LEGENDA_COLORS = {
    "Perkebunan":                    "#f59e0b",
    "Hutan Lahan Kering Primer":     "#15803d",
    "Hutan Lahan Kering Sekunder":   "#22c55e",
    "Hutan Rawa Primer":             "#0e7490",
    "Hutan Rawa Sekunder":           "#06b6d4",
    "Hutan Mangrove Primer":         "#1d4ed8",
    "Hutan Mangrove Sekunder":       "#3b82f6",
    "Hutan Tanaman":                 "#4ade80",
    "Belukar":                       "#84cc16",
    "Belukar Rawa":                  "#a3e635",
    "Pertanian Lahan Kering":        "#fb923c",
    "Pertanian Lahan Kering Campur": "#f97316",
    "Sawah":                         "#34d399",
    "Tambak":                        "#2dd4bf",
    "Transmigrasi":                  "#e879f9",
    "Pemukiman":                     "#f43f5e",
    "Tanah Terbuka":                 "#d1d5db",
    "Pertambangan":                  "#78716c",
    "Bandara / Pelabuhan":           "#a78bfa",
    "Tubuh Air":                     "#38bdf8",
    "Rawa":                          "#67e8f9",
}

# ── SLD builders ──────────────────────────────────────────────────────────────

def build_desa_sld() -> str:
    return (
        '<?xml version="1.0" encoding="UTF-8"?>'
        '<StyledLayerDescriptor version="1.0.0"'
        ' xmlns="http://www.opengis.net/sld"'
        ' xmlns:ogc="http://www.opengis.net/ogc"'
        ' xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"'
        ' xsi:schemaLocation="http://www.opengis.net/sld'
        ' http://schemas.opengis.net/sld/1.0.0/StyledLayerDescriptor.xsd">'
        '<NamedLayer><Name>desa_kalimantan</Name>'
        '<UserStyle><Title>Desa Kalimantan</Title>'
        '<FeatureTypeStyle><Rule>'
        '<PolygonSymbolizer>'
        '<Fill>'
        '<CssParameter name="fill">#9ca3af</CssParameter>'
        '<CssParameter name="fill-opacity">0.35</CssParameter>'
        '</Fill>'
        '<Stroke>'
        '<CssParameter name="stroke">#6b7280</CssParameter>'
        '<CssParameter name="stroke-width">0.6</CssParameter>'
        '</Stroke>'
        '</PolygonSymbolizer>'
        '</Rule></FeatureTypeStyle>'
        '</UserStyle></NamedLayer>'
        '</StyledLayerDescriptor>'
    )


def build_random_point_sld() -> str:
    def xml_escape(s: str) -> str:
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    rules = ""
    for name, color in LEGENDA_COLORS.items():
        safe = xml_escape(name)
        rules += (
            f'<Rule><Name>{safe}</Name>'
            f'<ogc:Filter><ogc:PropertyIsEqualTo>'
            f'<ogc:PropertyName>legenda</ogc:PropertyName>'
            f'<ogc:Literal>{safe}</ogc:Literal>'
            f'</ogc:PropertyIsEqualTo></ogc:Filter>'
            f'<PointSymbolizer><Graphic><Mark>'
            f'<WellKnownName>circle</WellKnownName>'
            f'<Fill>'
            f'<CssParameter name="fill">{color}</CssParameter>'
            f'<CssParameter name="fill-opacity">0.9</CssParameter>'
            f'</Fill>'
            f'<Stroke>'
            f'<CssParameter name="stroke">#ffffff</CssParameter>'
            f'<CssParameter name="stroke-width">0.4</CssParameter>'
            f'</Stroke>'
            f'</Mark><Size>5</Size></Graphic></PointSymbolizer>'
            f'</Rule>'
        )

    # Fallback rule for any unmatched legenda values
    fallback = (
        '<Rule><Name>Lainnya</Name><ElseFilter/>'
        '<PointSymbolizer><Graphic><Mark>'
        '<WellKnownName>circle</WellKnownName>'
        '<Fill>'
        '<CssParameter name="fill">#9ca3af</CssParameter>'
        '<CssParameter name="fill-opacity">0.7</CssParameter>'
        '</Fill>'
        '</Mark><Size>4</Size></Graphic></PointSymbolizer>'
        '</Rule>'
    )

    return (
        '<?xml version="1.0" encoding="UTF-8"?>'
        '<StyledLayerDescriptor version="1.0.0"'
        ' xmlns="http://www.opengis.net/sld"'
        ' xmlns:ogc="http://www.opengis.net/ogc"'
        ' xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"'
        ' xsi:schemaLocation="http://www.opengis.net/sld'
        ' http://schemas.opengis.net/sld/1.0.0/StyledLayerDescriptor.xsd">'
        '<NamedLayer><Name>random_point</Name>'
        '<UserStyle><Title>Tutupan Lahan</Title>'
        f'<FeatureTypeStyle>{rules}{fallback}</FeatureTypeStyle>'
        '</UserStyle></NamedLayer>'
        '</StyledLayerDescriptor>'
    )


# style_name → SLD builder function
STYLES = {
    "karyamas_desa_polygon":   build_desa_sld,
    "karyamas_random_point":   build_random_point_sld,
}

# ── Helpers ───────────────────────────────────────────────────────────────────

def _auth_header() -> str:
    """Return a Basic Auth header value."""
    token = base64.b64encode(
        f"{GEOSERVER_USER}:{GEOSERVER_PASSWORD}".encode()
    ).decode()
    return f"Basic {token}"


def _request(method: str, path: str, payload: dict | None = None) -> tuple[int, dict]:
    """
    Perform an HTTP request to the GeoServer REST API (JSON body).
    Returns (status_code, response_body_dict).
    """
    url = f"{GEOSERVER_URL}/rest/{path}"
    data = json.dumps(payload).encode("utf-8") if payload else None

    req = urllib.request.Request(
        url,
        data=data,
        method=method,
        headers={
            "Authorization": _auth_header(),
            "Content-Type":  "application/json",
            "Accept":        "application/json",
        },
    )

    status_code = 0
    resp_body = b""

    try:
        with urllib.request.urlopen(req) as resp:
            status_code = resp.status
            resp_body = resp.read()
    except urllib.error.HTTPError as e:
        status_code = e.code
        resp_body = e.read()
    except Exception as e:
        print(f"[ERROR] Request failed: {e}")
        return 0, {}

    if resp_body:
        try:
            return status_code, json.loads(resp_body)
        except json.JSONDecodeError:
            return status_code, {"error": resp_body.decode("utf-8", errors="ignore")}

    return status_code, {}


def _request_sld(method: str, path: str, sld_body: str) -> tuple[int, str]:
    """
    Perform an HTTP request with SLD XML body.
    Returns (status_code, response_text).
    """
    url = f"{GEOSERVER_URL}/rest/{path}"
    data = sld_body.encode("utf-8")

    req = urllib.request.Request(
        url,
        data=data,
        method=method,
        headers={
            "Authorization": _auth_header(),
            "Content-Type":  "application/vnd.ogc.sld+xml",
        },
    )

    try:
        with urllib.request.urlopen(req) as resp:
            return resp.status, resp.read().decode("utf-8", errors="ignore")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", errors="ignore")
    except Exception as e:
        print(f"[ERROR] SLD request failed: {e}")
        return 0, str(e)


def _get(path: str) -> tuple[int, dict]:
    return _request("GET", path)


def _post(path: str, payload: dict) -> tuple[int, dict]:
    return _request("POST", path, payload)

# ── Steps ─────────────────────────────────────────────────────────────────────

def wait_for_geoserver():
    """Poll GeoServer until it returns HTTP 200 on its REST API endpoint."""
    print(f"[HEALTH] Waiting for GeoServer to be ready at {GEOSERVER_URL} ...")
    url = f"{GEOSERVER_URL}/rest/about/version.json"

    for attempt in range(1, HEALTH_CHECK_MAX_RETRIES + 1):
        try:
            req = urllib.request.Request(
                url,
                headers={"Authorization": _auth_header()},
            )
            with urllib.request.urlopen(req, timeout=5) as resp:
                if resp.status == 200:
                    print(f"[HEALTH] GeoServer is ready! (attempt {attempt})")
                    return
        except Exception as e:
            print(f"[HEALTH] Attempt {attempt}/{HEALTH_CHECK_MAX_RETRIES} — not ready yet: {e}")

        time.sleep(HEALTH_CHECK_INTERVAL_S)

    print("[ERROR] GeoServer did not become ready in time. Exiting.")
    sys.exit(1)


def create_workspace():
    """Create the workspace if it doesn't already exist."""
    print(f"\n[WORKSPACE] Checking workspace '{WORKSPACE_NAME}' ...")
    status, _ = _get(f"workspaces/{WORKSPACE_NAME}.json")

    if status == 200:
        print(f"[WORKSPACE] Already exists — skipping.")
        return

    print(f"[WORKSPACE] Creating '{WORKSPACE_NAME}' ...")
    payload = {"workspace": {"name": WORKSPACE_NAME}}
    status, body = _post("workspaces", payload)

    if status in (200, 201):
        print(f"[WORKSPACE] Created successfully.")
    else:
        print(f"[ERROR] Failed to create workspace (HTTP {status}): {body}")
        sys.exit(1)


def create_datastore():
    """Create the PostGIS DataStore if it doesn't already exist."""
    print(f"\n[DATASTORE] Checking datastore '{DATASTORE_NAME}' ...")
    path = f"workspaces/{WORKSPACE_NAME}/datastores/{DATASTORE_NAME}.json"
    status, _ = _get(path)

    if status == 200:
        print(f"[DATASTORE] Already exists — skipping.")
        return

    print(f"[DATASTORE] Creating '{DATASTORE_NAME}' (PostGIS @ {PG_HOST}:{PG_PORT}/{PG_DATABASE}) ...")
    payload = {
        "dataStore": {
            "name": DATASTORE_NAME,
            "type": "PostGIS",
            "enabled": True,
            "connectionParameters": {
                "entry": [
                    {"@key": "host",                 "$": PG_HOST},
                    {"@key": "port",                 "$": PG_PORT},
                    {"@key": "database",             "$": PG_DATABASE},
                    {"@key": "user",                 "$": PG_USER},
                    {"@key": "passwd",               "$": PG_PASSWORD},
                    {"@key": "schema",               "$": PG_SCHEMA},
                    {"@key": "dbtype",               "$": "postgis"},
                    {"@key": "Loose bbox",           "$": "true"},
                    {"@key": "Estimated extends",    "$": "false"},
                    {"@key": "validate connections", "$": "true"},
                    {"@key": "Connection timeout",   "$": "20"},
                    {"@key": "fetch size",           "$": "1000"},
                    {"@key": "Max connections",      "$": "10"},
                    {"@key": "Min connections",      "$": "1"},
                ]
            },
        }
    }
    status, body = _post(f"workspaces/{WORKSPACE_NAME}/datastores", payload)

    if status in (200, 201):
        print(f"[DATASTORE] Created successfully.")
    else:
        print(f"[ERROR] Failed to create datastore (HTTP {status}): {body}")
        sys.exit(1)


def wait_for_tables(required_tables: list[str]):
    """Wait until all required tables are visible in the PostGIS DataStore."""
    print(f"\n[DEBUG] Waiting for tables {required_tables} to be available in '{DATASTORE_NAME}' ...")
    path = f"workspaces/{WORKSPACE_NAME}/datastores/{DATASTORE_NAME}/featuretypes.json?list=available"
    
    for attempt in range(HEALTH_CHECK_MAX_RETRIES):
        status, body = _get(path)
        if status == 200:
            avail = body.get("list", {}).get("string", [])
            missing = [t for t in required_tables if t not in avail]
            if not missing:
                print(f"[DEBUG] All {len(required_tables)} required tables found!")
                return
            else:
                print(f"[DEBUG] Waiting for missing tables: {missing} (found: {avail})")
        else:
            print(f"[DEBUG] Could not list tables (HTTP {status}). Waiting...")
        
        time.sleep(HEALTH_CHECK_INTERVAL_S)

    print("[ERROR] Timeout waiting for tables to appear in GeoServer!")
    sys.exit(1)


def publish_layer(layer: dict):
    """Publish a PostGIS table as a GeoServer FeatureType (layer)."""
    name  = layer["name"]
    title = layer["title"]
    srs   = layer["srs"]

    print(f"\n[LAYER] Checking layer '{name}' ...")
    path = f"workspaces/{WORKSPACE_NAME}/layers/{name}.json"
    status, _ = _get(path)

    if status == 200:
        print(f"[LAYER] '{name}' already exists — skipping.")
        return

    print(f"[LAYER] Publishing '{name}' as '{title}' ...")
    payload = {
        "featureType": {
            "name":       name,
            "nativeName": name,
            "title":      title,
            "srs":        srs,
            "nativeCRS":  srs,
            "projectionPolicy": "FORCE_DECLARED",
            "enabled":    True,
            "advertised": True,
        }
    }

    pub_path = f"workspaces/{WORKSPACE_NAME}/datastores/{DATASTORE_NAME}/featuretypes"
    status, body = _post(pub_path, payload)

    if status in (200, 201):
        print(f"[LAYER] '{name}' published successfully.")
    else:
        print(f"[ERROR] Failed to publish layer '{name}' (HTTP {status})")
        if "error" in body:
            print(f"[ERROR] Reason: {body['error'][:500]}...")


def create_style(style_name: str, sld_xml: str):
    """Create a named SLD style in GeoServer (idempotent — skips if already exists)."""
    print(f"\n[STYLE] Checking style '{style_name}' ...")
    status, _ = _get(f"styles/{style_name}.json")

    if status == 200:
        print(f"[STYLE] '{style_name}' already exists — updating SLD content.")
        # Update the SLD content even if the style exists (in case colors changed)
        status, resp = _request_sld("PUT", f"styles/{style_name}", sld_xml)
        if status in (200, 201):
            print(f"[STYLE] '{style_name}' updated successfully.")
        else:
            print(f"[WARN]  Could not update style '{style_name}' (HTTP {status}): {resp[:200]}")
        return

    print(f"[STYLE] Creating style '{style_name}' ...")

    # Step 1: Upload SLD content and create style in one step
    status, resp = _request_sld("POST", f"styles?name={style_name}", sld_xml)
    if status in (200, 201):
        print(f"[STYLE] '{style_name}' created successfully.")
    else:
        print(f"[ERROR] Failed to upload SLD for '{style_name}' (HTTP {status}): {resp[:200]}")


def set_default_style(layer_name: str, style_name: str):
    """Assign a named style as the default style for a layer."""
    print(f"[STYLE] Setting default style '{style_name}' on layer '{layer_name}' ...")
    payload = {"layer": {"defaultStyle": {"name": style_name}}}
    status, body = _request("PUT", f"layers/{WORKSPACE_NAME}:{layer_name}.json", payload)

    if status in (200, 201):
        print(f"[STYLE] Default style set successfully.")
    else:
        print(f"[WARN]  Could not set default style (HTTP {status}): {body}")


# ── Main ──────────────────────────────────────────────────────────────────────

def main():
    print("=" * 60)
    print("  GeoServer Auto-Configuration Script")
    print("=" * 60)

    wait_for_geoserver()
    create_workspace()
    create_datastore()

    # Wait for tables to appear in GeoServer before publishing
    wait_for_tables([layer["name"] for layer in LAYERS])

    # Publish layers
    for layer in LAYERS:
        publish_layer(layer)

    # Create SLD styles
    print("\n" + "─" * 60)
    print("  Creating SLD styles...")
    print("─" * 60)
    for style_name, sld_builder in STYLES.items():
        create_style(style_name, sld_builder())

    # Assign default styles to layers
    print("\n" + "─" * 60)
    print("  Assigning default styles to layers...")
    print("─" * 60)
    for layer in LAYERS:
        if "style" in layer:
            set_default_style(layer["name"], layer["style"])

    print("\n" + "=" * 60)
    print("  [DONE] GeoServer setup complete!")
    print(f"  Web UI : {GEOSERVER_URL}/web/")
    print(f"  WMS    : {GEOSERVER_URL}/{WORKSPACE_NAME}/wms")
    print(f"  WFS    : {GEOSERVER_URL}/{WORKSPACE_NAME}/wfs")
    print("=" * 60)


if __name__ == "__main__":
    main()
