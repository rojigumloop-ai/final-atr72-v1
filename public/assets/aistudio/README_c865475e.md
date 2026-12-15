# Kamus Singkatan (ATR ATA-100)

Aplikasi Android sederhana dan modern untuk mencari **singkatan (abbreviations)**
dari dokumen *Abreviations.pdf* (daftar singkatan dokumen ATR, gaya ATA-100,
35 halaman). Fiturnya sengaja fokus pada dua hal: **pencarian** dan **daftar**.

## Fitur

| Fitur | Detail |
|---|---|
| Pencarian instan | Menyaring saat mengetik; menyoroti kecocokan terbaik di urutan atas (sama persis → diawali → mengandung → cocok di definisi) |
| Daftar kartu modern | Material 3 (Jetpack Compose), kartu sudut membulat; satu kartu berisi seluruh arti dari satu singkatan |
| Salin ke clipboard | Ketuk baris arti (atau ikon salin) untuk menyalin `SINGKATAN = arti`; konfirmasi muncul sebagai snackbar |
| Tema terang & gelap | Otomatis mengikuti pengaturan sistem; Material You (warna dinamis) pada Android 12+, palet biru pada versi lebih lama |
| Bahasa antarmuka | Indonesia; isi daftar mengikuti teks asli dokumen (Inggris/Prancis) |

## Data

- **1.625 entri** (baris dokumen) → **1.485 singkatan unik**, tersimpan di
  `app/src/main/assets/abbreviations.json` (±68 KB, dimuat sekali saat aplikasi dibuka).
- Sumber: `Abreviations.pdf` (35 halaman hasil pemindaian). Definisi dipulihkan
  dengan OCR ulang 300 DPI lalu divalidasi silang terhadap lapisan teks PDF;
  baris ragu diverifikasi satu per satu terhadap citra halaman.
- Salinan data juga disediakan sebagai spreadsheet/teks: `data/abbreviations.csv`
  dan `data/abbreviations.json`.
- **Setia pada dokumen sumber**: gaya cetak dan salah ketik asli dipertahankan,
  mis. `CRZ – CRuiSe`, `ISOL – ISOLation`, `FBL – Funtional BaseLine`,
  `PAD – Pressurize an Depressurize (AMM)`, `CAT2 I CAT3A`, serta satu entri
  berbahasa Prancis (`RIC – Relève individuel de Contrôle (FR)`).
- Satu singkatan bisa punya beberapa arti (mis. `AC` mempunyai 4 arti) —
  semuanya tampil dalam satu kartu.

## Persyaratan build

- **Android Studio** Koala (atau lebih baru) dengan JDK 17
  (bundel di Android Studio sudah memenuhi).
- Tidak butuh koneksi API khusus; unduhan dependensi hanya saat sinkronisasi Gradle.

## Cara build

1. Ekstrak proyek, lalu buka folder `AbbreviationsApp` di **Android Studio**
   (File → Open).
2. Jika diminta, biarkan Android Studio melakukan **Gradle Sync** (butuh internet
   untuk mengunduh dependensi pertama kali).
3. Jalankan dengan tombol **Run** ▶ pada emulator atau perangkat fisik
   (minimum **Android 8.0 / API 26**).

> **Catatan wrapper:** arsip ini berisi `gradle/wrapper/gradle-wrapper.properties`
> tetapi **tidak** menyertakan `gradle-wrapper.jar` (berkas biner). Android Studio
> biasanya langsung menanganinya; bila Anda membangun lewat terminal dan
> `./gradlew` belum ada, jalankan satu kali di folder proyek:
> ```bash
> gradle wrapper --gradle-version 8.9
> ```
> (atau biarkan Android Studio membuatnya saat membuka proyek), lalu:
> ```bash
> ./gradlew :app:assembleDebug        # APK debug
> ./gradlew :app:testDebugUnitTest    # unit test pencarian
> ```

## Struktur proyek

```
AbbreviationsApp/
├── app/src/main/
│   ├── assets/abbreviations.json        ← data singkatan (1.625 entri)
│   ├── java/com/example/abbreviations/
│   │   ├── MainActivity.kt              ← titik masuk (edge-to-edge + tema)
│   │   ├── data/
│   │   │   ├── AbbrevEntry.kt           ← model kartu (singkatan + arti)
│   │   │   └── AbbrevRepository.kt      ← muat JSON + fungsi pencarian
│   │   └── ui/
│   │       ├── AbbreviationsApp.kt      ← layar utama (scaffold, state)
│   │       ├── AbbrevComponents.kt      ← SearchField, AbbrevCard, EmptyState
│   │       └── theme/                   ← warna, tipografi, tema terang/gelap
│   ├── res/                             ← string Indonesia, tema, ikon adaptif
│   └── AndroidManifest.xml
├── app/src/test/                        ← unit test fungsi pencarian (JUnit)
├── data/                                ← salinan data (CSV + JSON) untuk referensi
├── build.gradle.kts                     ← AGP 8.5.2, Kotlin 2.0.20, Compose
└── settings.gradle.kts
```

## Teknologi

- **Kotlin 2.0.20 + Jetpack Compose (BOM 2024.09.03), Material 3**
- **AGP 8.6.1**, Gradle 8.9, `compileSdk`/`targetSdk` 35, `minSdk` 26 (Android 8.0)
- Tidak ada dependensi jaringan/database — semua data lokal, ringan, dan privat.

## Kustomisasi cepat

- **Ganti nama aplikasi**: `app/src/main/res/values/strings.xml` → `app_name`.
- **Ganti warna**: `ui/theme/Color.kt` (dipakai bila warna dinamis nonaktif).
- **Perbarui data**: ganti `app/src/main/assets/abbreviations.json`
  (format `[{"a": "SINGKATAN", "d": "definisi"}, ...]`) — tidak perlu ubah kode.
