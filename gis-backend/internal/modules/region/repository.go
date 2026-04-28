package region

import "gorm.io/gorm"

// Repository defines the data-access contract for the region module.
type Repository interface {
	GetKabupaten() ([]RawSpatialResult, error)
	GetKecamatan(kabupaten string) ([]RawSpatialResult, error)
	GetDesa(kecamatan string) ([]RawSpatialResult, error)
	GetProvinsi() ([]string, error)
	GetLegenda(kabupaten, kecamatan, desa string) ([]LegendaItem, error)
}

type repository struct {
	db *gorm.DB
}

// NewRepository returns a concrete Repository backed by *gorm.DB.
func NewRepository(db *gorm.DB) Repository {
	return &repository{db: db}
}

func (r *repository) GetProvinsi() ([]string, error) {
	var results []string
	err := r.db.Model(&DesaKalimantan{}).
		Where("wadmpr IS NOT NULL AND wadmpr != ''").
		Distinct("wadmpr").
		Order("wadmpr ASC").
		Pluck("wadmpr", &results).Error
	return results, err
}

func (r *repository) GetKabupaten() ([]RawSpatialResult, error) {
	var results []RawSpatialResult
	err := r.db.Model(&DesaKalimantan{}).
		Select(`
			wadmkk as name, 
			ST_XMin(ST_Envelope(ST_Collect(geom))) as min_x, 
			ST_YMin(ST_Envelope(ST_Collect(geom))) as min_y,
			ST_XMax(ST_Envelope(ST_Collect(geom))) as max_x, 
			ST_YMax(ST_Envelope(ST_Collect(geom))) as max_y,
			ST_X(ST_Centroid(ST_Collect(geom))) as center_x,
			ST_Y(ST_Centroid(ST_Collect(geom))) as center_y
		`).
		Where("wadmkk IS NOT NULL AND wadmkk != ''").
		Group("wadmkk").
		Order("wadmkk ASC").
		Scan(&results).Error
	return results, err
}

func (r *repository) GetKecamatan(kabupaten string) ([]RawSpatialResult, error) {
	var results []RawSpatialResult
	err := r.db.Model(&DesaKalimantan{}).
		Select(`
			wadmkc as name, 
			ST_XMin(ST_Envelope(ST_Collect(geom))) as min_x, 
			ST_YMin(ST_Envelope(ST_Collect(geom))) as min_y,
			ST_XMax(ST_Envelope(ST_Collect(geom))) as max_x, 
			ST_YMax(ST_Envelope(ST_Collect(geom))) as max_y,
			ST_X(ST_Centroid(ST_Collect(geom))) as center_x,
			ST_Y(ST_Centroid(ST_Collect(geom))) as center_y
		`).
		Where("wadmkk = ? AND wadmkc IS NOT NULL AND wadmkc != ''", kabupaten).
		Group("wadmkc").
		Order("wadmkc ASC").
		Scan(&results).Error
	return results, err
}

func (r *repository) GetLegenda(kabupaten, kecamatan, desa string) ([]LegendaItem, error) {
	q := r.db.Model(&RandomPoint{}).
		Select("legenda as name, COUNT(*) as count").
		Where("legenda IS NOT NULL AND legenda != ''")

	if kabupaten != "" {
		q = q.Where("wadmkk = ?", kabupaten)
	}
	if kecamatan != "" {
		q = q.Where("wadmkc = ?", kecamatan)
	}
	if desa != "" {
		q = q.Where("wadmkd = ?", desa)
	}

	var results []LegendaItem
	err := q.Group("legenda").Order("count DESC").Scan(&results).Error
	return results, err
}

func (r *repository) GetDesa(kecamatan string) ([]RawSpatialResult, error) {
	var results []RawSpatialResult
	err := r.db.Model(&DesaKalimantan{}).
		Select(`
			wadmkd as name, 
			ST_XMin(ST_Envelope(ST_Collect(geom))) as min_x, 
			ST_YMin(ST_Envelope(ST_Collect(geom))) as min_y,
			ST_XMax(ST_Envelope(ST_Collect(geom))) as max_x, 
			ST_YMax(ST_Envelope(ST_Collect(geom))) as max_y,
			ST_X(ST_Centroid(ST_Collect(geom))) as center_x,
			ST_Y(ST_Centroid(ST_Collect(geom))) as center_y
		`).
		Where("wadmkc = ? AND wadmkd IS NOT NULL AND wadmkd != ''", kecamatan).
		Group("wadmkd").
		Order("wadmkd ASC").
		Scan(&results).Error
	return results, err
}
