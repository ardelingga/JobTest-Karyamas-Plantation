package region

// DesaKalimantan is the GORM model for the desa_kalimantan table.
// This matches the existing table structure in the database.
type DesaKalimantan struct {
	Gid    uint   `gorm:"primaryKey;column:gid" json:"gid"`
	Wadmpr string `gorm:"column:wadmpr" json:"wadmpr"` // Province
	Wadmkk string `gorm:"column:wadmkk" json:"wadmkk"` // Kabupaten/Kota
	Wadmkc string `gorm:"column:wadmkc" json:"wadmkc"` // Kecamatan
	Wadmkd string `gorm:"column:wadmkd" json:"wadmkd"` // Desa/Kelurahan
	Geom   string `gorm:"column:geom;type:geometry" json:"-"`
}

// TableName overrides the default table name to match the existing one.
func (DesaKalimantan) TableName() string {
	return "desa_kalimantan"
}

// SpatialData contains bounding box and center point coordinates.
type SpatialData struct {
	BBox   [4]float64 `json:"bbox"`   // [minX, minY, maxX, maxY]
	Center [2]float64 `json:"center"` // [long, lat]
}

// RegionResponse is a common structure for regional data with spatial info.
type RegionResponse struct {
	Name string `json:"name"`
	SpatialData
}

// KabupatenResponse is the response for kabupaten listing.
type KabupatenResponse RegionResponse

// KecamatanResponse is the response for kecamatan listing.
type KecamatanResponse RegionResponse

// DesaResponse is the response for desa listing.
type DesaResponse RegionResponse

// RandomPoint is the GORM model for the random_point table.
type RandomPoint struct {
	Gid    uint   `gorm:"primaryKey;column:gid"`
	Legenda string `gorm:"column:legenda"`
	Wadmpr string `gorm:"column:wadmpr"`
	Wadmkk string `gorm:"column:wadmkk"`
	Wadmkc string `gorm:"column:wadmkc"`
	Wadmkd string `gorm:"column:wadmkd"`
}

func (RandomPoint) TableName() string { return "random_point" }

// LegendaItem represents a distinct land-cover type with its count.
type LegendaItem struct {
	Name  string `json:"name"`
	Count int64  `json:"count"`
}

// RawSpatialResult is used to scan database rows with individual spatial coordinates.
type RawSpatialResult struct {
	Name    string  `gorm:"column:name"`
	MinX    float64 `gorm:"column:min_x"`
	MinY    float64 `gorm:"column:min_y"`
	MaxX    float64 `gorm:"column:max_x"`
	MaxY    float64 `gorm:"column:max_y"`
	CenterX float64 `gorm:"column:center_x"`
	CenterY float64 `gorm:"column:center_y"`
}
