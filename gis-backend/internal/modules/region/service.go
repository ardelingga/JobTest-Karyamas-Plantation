package region

import "errors"

// Service defines the business-logic contract for the region module.
type Service interface {
	GetKabupaten() ([]KabupatenResponse, error)
	GetKecamatan(kabupaten string) ([]KecamatanResponse, error)
	GetDesa(kecamatan string) ([]DesaResponse, error)
	GetProvinsi() ([]string, error)
	GetLegenda(kabupaten, kecamatan, desa string) ([]LegendaItem, error)
}

type service struct {
	repo Repository
}

// NewService returns a concrete Service that depends on a Repository.
func NewService(repo Repository) Service {
	return &service{repo: repo}
}

func (s *service) GetProvinsi() ([]string, error) {
	return s.repo.GetProvinsi()
}

func (s *service) GetKabupaten() ([]KabupatenResponse, error) {
	rawResults, err := s.repo.GetKabupaten()
	if err != nil {
		return nil, err
	}

	var results []KabupatenResponse
	for _, res := range rawResults {
		results = append(results, KabupatenResponse{
			Name: res.Name,
			SpatialData: SpatialData{
				BBox:   [4]float64{res.MinX, res.MinY, res.MaxX, res.MaxY},
				Center: [2]float64{res.CenterX, res.CenterY},
			},
		})
	}
	return results, nil
}

func (s *service) GetKecamatan(kabupaten string) ([]KecamatanResponse, error) {
	if kabupaten == "" {
		return nil, errors.New("kabupaten is required")
	}

	rawResults, err := s.repo.GetKecamatan(kabupaten)
	if err != nil {
		return nil, err
	}

	var results []KecamatanResponse
	for _, res := range rawResults {
		results = append(results, KecamatanResponse{
			Name: res.Name,
			SpatialData: SpatialData{
				BBox:   [4]float64{res.MinX, res.MinY, res.MaxX, res.MaxY},
				Center: [2]float64{res.CenterX, res.CenterY},
			},
		})
	}
	return results, nil
}

func (s *service) GetLegenda(kabupaten, kecamatan, desa string) ([]LegendaItem, error) {
	return s.repo.GetLegenda(kabupaten, kecamatan, desa)
}

func (s *service) GetDesa(kecamatan string) ([]DesaResponse, error) {
	if kecamatan == "" {
		return nil, errors.New("kecamatan is required")
	}

	rawResults, err := s.repo.GetDesa(kecamatan)
	if err != nil {
		return nil, err
	}

	var results []DesaResponse
	for _, res := range rawResults {
		results = append(results, DesaResponse{
			Name: res.Name,
			SpatialData: SpatialData{
				BBox:   [4]float64{res.MinX, res.MinY, res.MaxX, res.MaxY},
				Center: [2]float64{res.CenterX, res.CenterY},
			},
		})
	}
	return results, nil
}
