export const LEGENDA_COLORS: Record<string, string> = {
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
};

export function getLegendaColor(name: string): string {
  if (LEGENDA_COLORS[name]) return LEGENDA_COLORS[name];
  let hash = 0;
  for (let i = 0; i < name.length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash);
  const hue = Math.abs(hash) % 360;
  return `hsl(${hue},65%,55%)`;
}

// SLD_BODY generators — minified XML to keep URL params short

export function buildDesaSld(): string {
  return `<?xml version="1.0" encoding="UTF-8"?><StyledLayerDescriptor version="1.0.0" xmlns="http://www.opengis.net/sld" xmlns:ogc="http://www.opengis.net/ogc" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://www.opengis.net/sld http://schemas.opengis.net/sld/1.0.0/StyledLayerDescriptor.xsd"><NamedLayer><Name>desa_kalimantan</Name><UserStyle><FeatureTypeStyle><Rule><PolygonSymbolizer><Fill><CssParameter name="fill">#9ca3af</CssParameter><CssParameter name="fill-opacity">0.35</CssParameter></Fill><Stroke><CssParameter name="stroke">#6b7280</CssParameter><CssParameter name="stroke-width">0.6</CssParameter></Stroke></PolygonSymbolizer></Rule></FeatureTypeStyle></UserStyle></NamedLayer></StyledLayerDescriptor>`;
}

export function buildRandomPointSld(legendaNames: string[]): string {
  const items = legendaNames.length > 0 ? legendaNames : Object.keys(LEGENDA_COLORS);

  const rules = items.map((name) => {
    const color = getLegendaColor(name);
    const safe = name.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    return `<Rule><ogc:Filter><ogc:PropertyIsEqualTo><ogc:PropertyName>legenda</ogc:PropertyName><ogc:Literal>${safe}</ogc:Literal></ogc:PropertyIsEqualTo></ogc:Filter><PointSymbolizer><Graphic><Mark><WellKnownName>circle</WellKnownName><Fill><CssParameter name="fill">${color}</CssParameter><CssParameter name="fill-opacity">0.9</CssParameter></Fill><Stroke><CssParameter name="stroke">#ffffff</CssParameter><CssParameter name="stroke-width">0.4</CssParameter></Stroke></Mark><Size>5</Size></Graphic></PointSymbolizer></Rule>`;
  }).join("");

  // ElseFilter for any unmatched legenda values
  const fallback = `<Rule><ElseFilter/><PointSymbolizer><Graphic><Mark><WellKnownName>circle</WellKnownName><Fill><CssParameter name="fill">#9ca3af</CssParameter><CssParameter name="fill-opacity">0.7</CssParameter></Fill></Mark><Size>4</Size></Graphic></PointSymbolizer></Rule>`;

  return `<?xml version="1.0" encoding="UTF-8"?><StyledLayerDescriptor version="1.0.0" xmlns="http://www.opengis.net/sld" xmlns:ogc="http://www.opengis.net/ogc" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://www.opengis.net/sld http://schemas.opengis.net/sld/1.0.0/StyledLayerDescriptor.xsd"><NamedLayer><Name>random_point</Name><UserStyle><FeatureTypeStyle>${rules}${fallback}</FeatureTypeStyle></UserStyle></NamedLayer></StyledLayerDescriptor>`;
}
