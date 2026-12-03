# ASN KBBI

Kamus Besar Bahasa Indonesia luring untuk Android. Ketik sebagian kata, hasil langsung muncul tanpa koneksi internet.

| | |
|---|---|
| **Pengembang** | Alpi Sukrian Nasution |
| **Perusahaan** | ASN Studio |
| **Rangkaian aplikasi** | ASN Suite |
| **Versi** | 1.2 (versionCode 3) |
| **ID aplikasi** | `com.asnstudio.asnkbbi` |
| **Nama berkas APK** | `ASN KBBI v1.2.apk` |

> **Fork.** ASN KBBI adalah hasil fork dari [Kamus-Inggris-Indonesia](https://github.com/abdularis/Kamus-Inggris-Indonesia) karya [abdularis](https://github.com/abdularis). Source code sudah banyak diubah; dari proyek asal hanya tata letak tampilan kamus yang dipakai. Rincian atribusi dan status lisensi proyek asal ada di [LICENSES.md](LICENSES.md) (bagian 2). Riwayat perubahan ada di [CHANGELOG.md](CHANGELOG.md).

> **Penting — data kamus.** Isi kamus (kata dan arti) adalah karya berhak cipta Badan Pengembangan dan Pembinaan Bahasa, Kemendikbudristek RI. Repositori ini tidak memuat dokumen izin pemakaiannya. Baca bagian *Data kamus* di [LICENSES.md](LICENSES.md) sebelum membagikan APK atau repositori ini.

## Fungsi dan fitur

- **Pencarian langsung (as-you-type)** berdasarkan awalan kata, maksimal 30 hasil, diurutkan dari kata terpendek.
- **Normalisasi kueri**: huruf besar/kecil diabaikan, tanda diakritik dibuang (`pêpêt` → `pepet`), tanda baca dibuang, tanda hubung dan angka dipertahankan. Panjang masukan dibatasi 40 karakter.
- **Pencarian cadangan untuk klitik**: jika tidak ada kata berawalan yang cocok, akhiran partikel (`-lah`, `-kah`, `-pun`) dan pronomina (`-nya`, `-ku`, `-mu`) dilepas lalu dicari kembali (`bukunya` → `buku`).
- **Entri terstruktur**: suku kata, pelafalan, catatan bentuk tidak baku, dan daftar definisi bernomor. Bagian *Contoh* dan *Turunan* dapat dibuka dengan mengetuk entri (animasi tinggi 250 ms).
- **Ucapan kata**: ketuk kata utama untuk mendengar pelafalannya lewat mesin text-to-speech perangkat (lokal `id-ID`, cadangan `en-US` bila data suara Indonesia tidak ada).
- **Sepenuhnya luring dan tanpa izin**: manifest tidak meminta izin apa pun, termasuk `INTERNET`.
- **Tema gelap**, tipografi Manrope (skala ukuran di bagian *Tipografi dan identitas visual*), tata letak menyesuaikan tablet (margin 24 dp pada sw600dp, 32 dp pada sw840dp), dan layar splash Android 12+.

Bahasa antarmuka: Bahasa Indonesia (satu-satunya set string, di `res/values/strings.xml`).

## Tipografi dan identitas visual

| Elemen | Ukuran | Token / style |
|---|---|---|
| Tulisan "KBBI" di toolbar (rata tengah) | 24 sp | `asn_text_app_title` / `ASN.Text.AppTitle` |
| Kata utama (headword) | 18 sp | `asn_text_headword` / `ASN.Text.Headword` |
| Kolom pencarian (placeholder dan teks ketikan) | 18 sp | `asn_text_input` / `ASN.Text.Input` |
| Arti dan seluruh sub-section | 14,5 sp | `asn_text_definition` / `ASN.Text.Definition` |

- **Sub-section-heading** (`Definisi`, `Contoh`, `Turunan`, dan sejenisnya) memakai teks normal dengan weight tebal (Manrope 700) dan jarak antarkarakter 0 (`CustomTypefaceSpan.heading`), sehingga terpisah jelas dari teks definisi. Teks lain pada entri tetap memakai jarak antarkarakter 0,009 em.
- **Umpan balik sentuh (ripple)** lembut: warna dari `res/color/asn_ripple.xml` (10% saat ditekan/fokus, 6% saat hover); baris daftar memakai `asn_item_ripple` dan tombol ikon memakai ripple bermask lingkaran 40 dp.
- **Kursor** kolom pencarian memakai token `asn_cursor`, yang merujuk ke warna teks utama (`asn_text_primary`, `#E8E9EC`).
- **Ikon aplikasi**: foreground `#F2F3F5` (kedua path pada `ic_launcher_foreground.xml`), background `#1C1D21` (`ic_launcher_background`). Ikon yang sama dipakai untuk ikon bulat, lapisan monokrom, dan layar splash Android 12+.

## Arsitektur

Aplikasi satu layar dengan tiga lapisan, tanpa framework injeksi dependensi maupun library UI di luar AppCompat.

```
DictionaryActivity ──► Dictionary (singleton) ──► DbHelper (SQLiteAssetHelper)
   │  WordAdapter           │  1 thread latar            │
   │  ResultFormatter       │  cache LRU 100 kueri       └─ assets/databases/data.db.gz
   └─ Speaker (TTS)         └─ SearchHelper                  (disalin & didekompres sekali
                                                              saat peluncuran pertama)
```

| Kelas | Peran |
|---|---|
| `ui.DictionaryActivity` | Satu-satunya layar; menghubungkan kolom pencarian, daftar hasil, pesan status, ucapan, dan animasi buka/tutup entri. |
| `ui.WordAdapter` | `ArrayAdapter` daftar hasil; menampilkan ikon speaker dan teks entri terformat. |
| `data.Dictionary` | Akses database di satu thread latar. Setiap pencarian diberi nomor urut agar hasil lama yang terlambat dibuang; hasil di-cache (LRU 100 kueri). Hasil dikirim ke thread utama lewat listener. |
| `data.SearchHelper` | Normalisasi kueri, batas atas pencarian awalan, dan kandidat akhiran untuk pencarian cadangan. |
| `data.Word` | Model entri: kata, isi ringkas, dan isi tambahan (*Contoh*, *Turunan*) yang dapat dibuka/ditutup. |
| `data.DbHelper` | `SQLiteAssetHelper` yang menyalin `data.db` dari aset terkompresi gzip. |
| `util.ResultFormatter` | Mengubah teks entri bertanda menjadi `Spannable`: heading tebal tanpa jarak antarkarakter, miring (kemiringan sintetis), jarak antarbagian, dan indentasi menggantung untuk nomor/butir. |
| `util.Speaker` | Pembungkus `TextToSpeech`. |
| `util.Fonts`, `CustomTypefaceSpan`, `HangingIndentSpan`, `SectionSpacingSpan`, `SpeakerIconSpan` | Pendukung tipografi dan tata letak teks. |

### Format database

Tabel tunggal `entries(id, word, key, len, body, more)` dengan indeks `idx_entries_key(key, len)`.

- `key`: bentuk ternormalisasi kata (kunci pencarian); `word`: bentuk tampilan (`NULL` bila sama dengan `key`); `len`: panjang `key`.
- `body`: teks ringkas entri; `more`: teks *Contoh*/*Turunan* (dapat `NULL`).
- Penanda gaya memakai karakter area pribadi Unicode: `U+E000`/`U+E001` tebal, `U+E002`/`U+E003` miring, `U+E004` pemisah bagian, `U+E005` titik potong antara isi ringkas dan isi tambahan.
- Saat ini berisi 190.274 entri (41.227 di antaranya memiliki bagian tambahan); sekitar 35 MB setelah didekompres, 12 MB dalam bentuk `.gz`.

`tools/build_kbbi_db.py` membangun `data.db.gz` dari berkas CSV dengan kolom `kata, lema, pelafalan, makna, contoh, turunan`. Berkas CSV sumber **tidak disertakan** di repositori ini.

```bash
python3 tools/build_kbbi_db.py --csv sumber.csv
```

## Teknologi dan dependency

- Bahasa: Java 8 (source/target compatibility); skrip alat: Python 3.
- Android Gradle Plugin 8.2.2, Gradle 8.5, `compileSdk` 34, `targetSdk` 34, `minSdk` 26.

| Dependency | Versi | Dipakai untuk |
|---|---|---|
| `androidx.appcompat:appcompat` | 1.6.1 | `AppCompatActivity`, `Toolbar`, tema dasar |
| `com.readystatesoftware.sqliteasset:sqliteassethelper` | 2.0.1 | Menyalin database dari aset |
| `junit:junit` (khusus tes) | 4.13.2 | Tes unit |

Font Manrope (OFL-1.1) dibundel di `res/font/` sebagai tiga berkas statis (`manrope_static_regular.ttf`, `manrope_static_semibold.ttf`, `manrope_static_bold.ttf`; bobot 400, 600, 700) yang dipetakan lewat `manrope.xml`, `manrope_regular.xml`, `manrope_semibold.xml`, dan `manrope_bold.xml`. Rincian lisensi, pemilik hak cipta, dan kewajiban atribusi ada di [LICENSES.md](LICENSES.md).

Identitas build (nama aplikasi, pengembang, perusahaan, suite, dan ID aplikasi) didefinisikan sekali di bagian atas `app/build.gradle`, lalu dipakai untuk `namespace`, `applicationId`, nama berkas APK, dan `<meta-data>` (`com.asnstudio.app_name`, `.developer`, `.company`, `.suite`) di `AndroidManifest.xml` hasil build.

## Persyaratan sistem

**Perangkat**: Android 8.0 (API 26) atau lebih baru. Ruang penyimpanan kosong secukupnya untuk APK (perkiraan 13–15 MB, belum diukur) dan salinan database (±35 MB); layar menampilkan pesan bila database gagal dibuka. Mesin text-to-speech perangkat diperlukan hanya untuk fitur ucapan.

**Pengembangan**: JDK 17, Android SDK Platform 34 dan Build-Tools 34.0.0, Gradle 8.5 (atau Android Studio yang kompatibel dengan AGP 8.2.2).

## Konfigurasi dan build

```bash
gradle assembleDebug          # hasil: app/build/outputs/apk/debug/ASN KBBI v1.2.apk
gradle testDebugUnitTest      # tes unit
```

Nama berkas APK diatur di `app/build.gradle` dengan pola `ASN KBBI v<versionName>.apk`.

APK debug ditandatangani dengan debug keystore bawaan Android Gradle Plugin (`~/.android/debug.keystore`, dibuat otomatis); tidak ada keystore atau kata sandi di repositori.

> **Catatan wrapper.** `gradle/wrapper/gradle-wrapper.jar` pada repositori ini berasal dari Gradle 2.10 (2015) dan skrip `gradlew` juga bergaya versi lama, sedangkan `gradle-wrapper.properties` menunjuk Gradle 8.5. Sebelum memakai `./gradlew`, buat ulang wrapper dengan Gradle terpasang: `gradle wrapper --gradle-version 8.5`.

### GitHub Actions

`.github/workflows/build.yml` berjalan pada setiap `push` dan secara manual (`workflow_dispatch`): menyiapkan JDK 17 dan Gradle 8.5, menjalankan `assembleDebug`, lalu mengunggah APK sebagai *artifact* `asn-kbbi-debug-apk` (disimpan 30 hari). Workflow tidak membuat release, tag, deployment, maupun publikasi. Karena keystore debug dibuat baru pada setiap run, tanda tangan APK dari run berbeda tidak sama; copot pemasangan versi lama sebelum memasang yang baru.

## Struktur proyek

```
.
├── .github/workflows/build.yml         CI: build APK debug
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/databases/data.db.gz
│       │   ├── java/com/asnstudio/asnkbbi/
│       │   │   ├── data/    Dictionary, DbHelper, SearchHelper, Word
│       │   │   ├── ui/      DictionaryActivity, WordAdapter
│       │   │   └── util/    ResultFormatter, Speaker, Fonts, span pendukung
│       │   └── res/         anim, color, drawable, font, interpolator, layout, mipmap-anydpi, values*
│       └── test/            SearchHelperTest, WordTest
├── tools/build_kbbi_db.py              Pembangun database dari CSV
├── build.gradle  settings.gradle  gradle.properties
├── gradle/wrapper/  gradlew  gradlew.bat
├── CHANGELOG.md
├── LICENSES.md
└── README.md
```

Resource memakai awalan `asn_` untuk token desain ASN Suite (warna, dimensi, tipografi, gerak).

## Batasan yang diketahui

- Beberapa entri memiliki teks yang hilang pada data sumber, misalnya `(misalnya )` dengan contoh kosong (±16 entri) dan tanda kurung kosong (±24 entri). Perbaikannya perlu dilakukan pada CSV sumber.
- Bila mesin text-to-speech tidak tersedia, mengetuk kata tidak menghasilkan suara dan tidak ada pesan.
- `sqliteassethelper` tidak lagi dipelihara (rilis terakhir 2014).

## Lisensi dan atribusi

- **Proyek asal (fork)**: [Kamus-Inggris-Indonesia](https://github.com/abdularis/Kamus-Inggris-Indonesia) oleh abdularis. Repositori tersebut tidak mencantumkan lisensi (diperiksa 3 Desember 2026), jadi tidak ada izin tertulis yang dapat diteruskan oleh dokumen ini. Rincian ada di [LICENSES.md](LICENSES.md) bagian 2.
- **Karya baru dan kustomisasi**: seluruh aset dan kode yang baru atau dikustomisasi secara mandiri adalah karya Alpi Sukrian Nasution © 2026 (ASN Studio, ASN Suite); lihat [LICENSES.md](LICENSES.md) bagian 3.
- **Komponen pihak ketiga dan data kamus**: lihat [LICENSES.md](LICENSES.md).

Lisensi terbuka untuk karya ASN Studio belum ditetapkan, sehingga seluruh hak dicadangkan.
