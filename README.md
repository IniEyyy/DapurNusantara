# DapurNusantara

Aplikasi katalog resep Android. Data utama disimpan di SQLite lokal dengan Room. Katalog dunia diambil dari DummyJSON.

## Demo

[![Pratinjau demo DapurNusantara](docs/demo/demo-preview.gif)](docs/demo/DapurNusantara-demo.mp4)

[Putar video demo lengkap (34 detik, MP4)](docs/demo/DapurNusantara-demo.mp4). Alur: beranda, filter Sapi, cari `ayam`, detail dan favorit, rencana Senin, daftar belanja, lalu tab Favorit.

## Fitur

- 30 resep Nusantara dengan foto asli dari Wikimedia Commons.
- Sinkronisasi 50 resep dunia dari DummyJSON, lengkap dengan foto asli, waktu masak, porsi, tingkat kesulitan, dan rating.
- Pencarian resep dan bahan dari data lokal, termasuk padanan nama bahan Indonesia.
- Filter kategori: Ayam, Sapi, Seafood, Sayur, Dessert, Lainnya.
- Resep acak dari katalog dunia.
- Favorit.
- Rencana masak tujuh hari dan daftar belanja.
- Tambah resep sendiri lengkap dengan foto, bahan, dan langkah.
- Kredit foto tampil di detail resep Nusantara.

## Stack

Kotlin, XML Views, Fragment, Material 3, Room dengan FTS4, Retrofit dan Moshi, OkHttp, Coil, Coroutines dan Flow, ViewModel.

## Build

Prasyarat: Android Studio, JDK 17, Android SDK 36.

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

## Test

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

Tes instrumentasi membutuhkan emulator atau perangkat yang terhubung.

## Struktur

- `data/local`: Room, DAO, entity, trigger FTS.
- `data/remote`: klien DummyJSON, parser bahan, mapper.
- `data/RecipeRepository`: sumber data tunggal untuk UI.
- `ui/main`: layar jelajah dan pencarian.
- `ui/detail`: detail resep, metadata, dan favorit.
- `ui/favorites`: daftar favorit.
- `ui/plan`: rencana masak tujuh hari.
- `ui/shopping`: daftar belanja.
- `ui/add`: form resep buatan sendiri.

## API

DummyJSON, `https://dummyjson.com/`, tanpa API key. Aplikasi memanggil `GET /recipes?limit=0`, memetakan hasilnya, lalu menyimpannya ke Room. Pencarian dan filter berjalan lokal lewat FTS4.

## Kredit foto

Foto resep Nusantara berasal dari Wikimedia Commons dengan lisensi CC BY dan CC BY-SA. Daftar lengkap ada di [docs/PHOTO_CREDITS.md](docs/PHOTO_CREDITS.md) dan atribusinya tampil di layar detail resep.
