export interface RegionData {
  kabupaten: string;
  kecamatan: {
    name: string;
    desa: string[];
  }[];
}

// 3 dummy kabupaten — real data from jobtest_gis_db (desa_kalimantan, Kalimantan Barat)
export const REGIONS: RegionData[] = [
  {
    kabupaten: "Ketapang",
    kecamatan: [
      {
        name: "Air Upas",
        desa: [
          "Air Durian Jaya",
          "Air Upas",
          "Banda Sari",
          "Gahang",
          "Harapan Baru",
          "Mekar Jaya",
          "Membuluh Baru",
          "Sari Bekayas",
          "Suka Ria",
        ],
      },
      {
        name: "Benua Kayong",
        desa: [
          "Banjar Sari",
          "Paya Kumang",
          "Suka Maju",
          "Tanjung Baik Budi",
        ],
      },
      {
        name: "Delta Pawan",
        desa: ["Kantor", "Mulia Baru", "Sampit", "Tengah", "Tengah Baru"],
      },
    ],
  },
  {
    kabupaten: "Kubu Raya",
    kecamatan: [
      {
        name: "Sungai Raya",
        desa: [
          "Arang Limbung",
          "Gunung Tamang",
          "Kalibandung",
          "Kapur",
          "Kuala Dua",
          "Limbung",
          "Madu Sari",
          "Mekar Baru",
          "Mekar Sari",
          "Parit Baru",
          "Sungai Ambangah",
          "Sungai Asam",
          "Sungai Bulan",
          "Sungai Raya",
          "Tebang Kacang",
          "Teluk Kapuas",
        ],
      },
      {
        name: "Sungai Kakap",
        desa: [
          "Punggur Besar",
          "Punggur Kecil",
          "Sungai Kakap",
          "Sungai Itik",
          "Tanjung Saleh",
        ],
      },
      {
        name: "Batu Ampar",
        desa: ["Batu Ampar", "Batu Ampar Laut", "Mendalok", "Nipah Panjang"],
      },
    ],
  },
  {
    kabupaten: "Sambas",
    kecamatan: [
      {
        name: "Sambas",
        desa: [
          "Dalam Kaum",
          "Durian",
          "Gapura",
          "Jagur",
          "Kartiasa",
          "Lorong",
          "Lubuk Dagang",
          "Lumbang",
          "Pasar Melayu",
          "Pendawan",
          "Saing Rambi",
          "Sebayan",
          "Semangau",
          "Sumber Harapan",
          "Sungai Rambah",
          "Tanjung Bugis",
          "Tanjung Mekar",
          "Tumuk Manggis",
        ],
      },
      {
        name: "Tebas",
        desa: [
          "Bukit Segoler",
          "Serindang",
          "Tebas Kuala",
          "Tebas Sungai",
        ],
      },
      {
        name: "Galing",
        desa: ["Bagak Sahwa", "Galing", "Semanga", "Sungai Kali"],
      },
    ],
  },
];
