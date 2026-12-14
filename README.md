# DapurNusantara

Aplikasi katalog resep Android. Data utama disimpan di SQLite lokal dengan Room. Resep tambahan diambil dari TheMealDB.

## Fitur

- Pencarian resep dan bahan dari data lokal.
- Filter kategori: Ayam, Sapi, Seafood, Sayur, Dessert.
- Pencarian online TheMealDB, hasil disimpan ke SQLite.
- Resep acak dari API.
- Favorit.
- Seed 30 resep Indonesia yang tetap bisa dipakai tanpa internet.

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
- `data/remote`: TheMealDB, parser bahan, mapper.
- `data/RecipeRepository`: sumber data tunggal untuk UI.
- `ui/main`: layar split pencarian dan daftar.
- `ui/detail`: detail resep dan favorit.
- `ui/favorites`: daftar favorit.

## API

TheMealDB, `https://www.themealdb.com/api/json/v1/1/`, test key `1`.
