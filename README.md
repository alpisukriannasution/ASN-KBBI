# ASN KBBI

Aplikasi kamus bahasa Indonesia luring untuk Android. Ketik sebagian kata, hasil langsung muncul tanpa koneksi internet. Bagian dari **ASN Suite**.

| | |
|---|---|
| Versi | 1.2 (versionCode 3) |
| Pengembang | Alpi Sukrian Nasution, ASN Studio |
| ID aplikasi | `com.asnstudio.asnkbbi` |
| Android | minimum 8.0 (API 26); compileSdk dan targetSdk 34 |
| Berkas APK | `ASN KBBI v1.2.apk` |

Saya mengembangkan ASN KBBI sebagai *custom build* dari [Kamus-Inggris-Indonesia](https://github.com/abdularis/Kamus-Inggris-Indonesia) oleh abdularis. Source code telah banyak saya ubah; dari proyek asal, yang saya pakai hanya tata letak tampilan kamus. Rincian atribusi ada di [LICENSES.md](LICENSES.md).

## Fitur

- **Pencarian langsung** berdasarkan awalan, maksimum 30 hasil, diurutkan dari kata terpendek.
- **Normalisasi kueri**: huruf besar/kecil dan diakritik diabaikan (`pêpêt` → `pepet`), tanda baca dibuang, tanda hubung dan angka dipertahankan; maksimum 40 karakter.
- **Pencarian cadangan klitik**: bila tak ada kata berawalan yang cocok, partikel (`-lah`, `-kah`, `-pun`) dan pronomina (`-nya`, `-ku`, `-mu`) dilepas lalu dicari kembali (`bukunya` → `buku`).
- **Entri terstruktur**: suku kata, pelafalan, bentuk tidak baku, dan definisi bernomor; bagian *Contoh* dan *Turunan* dibuka dengan mengetuk entri.
- **Ucapan kata** lewat text-to-speech perangkat (`id-ID`, cadangan `en-US` bila data suara Indonesia tidak ada).
- Tanpa izin aplikasi, termasuk `INTERNET`.
- Tema gelap, font Manrope, tata letak tablet (margin 24 dp pada sw600dp, 32 dp pada sw840dp), dan splash screen Android 12+.

Antarmuka berbahasa Indonesia (`res/values/strings.xml`).

## Tipografi

| Elemen | Ukuran | Token |
|---|---|---|
| Judul "KBBI" di toolbar (rata tengah) | 24 sp | `asn_text_app_title` |
| Kata utama | 18 sp | `asn_text_headword` |
| Kolom pencarian | 18 sp | `asn_text_input` |
| Arti dan sub-section | 14,5 sp | `asn_text_definition` |

- Heading sub-section (`Definisi`, `Contoh`, `Turunan`) memakai Manrope 700 dengan jarak antarkarakter 0; teks lain 0,009 em.
- Ripple lembut dari `res/color/asn_ripple.xml` (10% saat ditekan/fokus, 6% saat hover); tombol ikon memakai mask lingkaran 40 dp.
- Kursor kolom pencarian mengikuti `asn_text_primary` (`#E8E9EC`).
- Ikon aplikasi: foreground `#F2F3F5`, background `#1C1D21`; dipakai juga untuk ikon bulat, lapisan monokrom, dan splash.

## Arsitektur

Satu layar, tiga lapisan, tanpa injeksi dependensi maupun library UI di luar AppCompat.

```
DictionaryActivity ──► Dictionary (singleton) ──► DbHelper (SQLiteAssetHelper)
   │ WordAdapter            │ satu thread latar        └─ assets/databases/data.db.gz
   │ ResultFormatter        │ cache LRU 100 kueri         (disalin dan didekompres sekali
   └ Speaker (TTS)          └ SearchHelper                 saat peluncuran pertama)
```

| Kelas | Peran |
|---|---|
| `ui.DictionaryActivity` | Layar tunggal: kolom pencarian, daftar hasil, pesan status, ucapan, animasi buka/tutup entri |
| `ui.WordAdapter` | Daftar hasil dengan ikon speaker dan teks terformat |
| `data.Dictionary` | Akses database pada satu thread latar; hasil lama yang terlambat dibuang lewat nomor urut; cache LRU |
| `data.SearchHelper` | Normalisasi kueri, batas atas pencarian awalan, kandidat akhiran |
| `data.Word` | Model entri: kata, isi ringkas, isi tambahan (*Contoh*, *Turunan*) |
| `data.DbHelper` | Menyalin `data.db` dari aset gzip |
| `util.ResultFormatter` | Mengubah teks entri bertanda menjadi `Spannable` (heading tebal, miring, jarak antarbagian, indentasi menggantung) |
| `util.Speaker` | Pembungkus `TextToSpeech` |
| `util.Fonts`, `CustomTypefaceSpan`, `HangingIndentSpan`, `SectionSpacingSpan`, `SpeakerIconSpan` | Pendukung tipografi dan tata letak teks |

### Format database

Tabel `entries(id, word, key, len, body, more)` dengan indeks `idx_entries_key(key, len)`.

- `key`: bentuk ternormalisasi (kunci pencarian); `word`: bentuk tampilan (`NULL` bila sama dengan `key`); `len`: panjang `key`.
- `body`: isi ringkas; `more`: *Contoh*/*Turunan* (dapat `NULL`).
- Penanda gaya memakai karakter area pribadi Unicode: `U+E000`/`U+E001` tebal, `U+E002`/`U+E003` miring, `U+E004` pemisah bagian, `U+E005` titik potong isi ringkas/tambahan.

**Berkas data tidak disertakan di repositori.** `tools/build_kbbi_db.py` membangun `data.db.gz` dari CSV berkolom `kata, lema, pelafalan, makna, contoh, turunan`. Sediakan CSV sendiri, lalu letakkan hasilnya di `app/src/main/assets/databases/`.

```bash
python3 tools/build_kbbi_db.py --csv sumber.csv
```

## Teknologi

| Komponen | Versi |
|---|---|
| Java (source/target); skrip alat Python 3 | 8 |
| Android Gradle Plugin | 8.2.2 |
| Gradle | 8.5 |
| `androidx.appcompat:appcompat` | 1.6.1 |
| `com.readystatesoftware.sqliteasset:sqliteassethelper` | 2.0.1 |
| `junit:junit` (uji unit) | 4.13.2 |

Font Manrope (OFL-1.1) dibundel sebagai tiga berkas statis (`manrope_static_{regular,semibold,bold}.ttf`; bobot 400, 600, 700) yang dipetakan lewat `manrope*.xml` di `res/font/`.

Identitas build (nama, pengembang, perusahaan, suite, ID aplikasi) didefinisikan sekali di awal `app/build.gradle`, lalu dipakai untuk `namespace`, `applicationId`, nama APK, dan `<meta-data>` pada `AndroidManifest.xml` hasil build.

## Struktur proyek

```
.github/workflows/build.yml
app/src/main/assets/databases/  tempat data.db.gz (berkas data tidak disertakan di repositori)
app/src/main/java/com/asnstudio/asnkbbi/{data,ui,util}
app/src/main/res/               anim, color, drawable, font, interpolator, layout, mipmap-anydpi, values*
app/src/test/                   SearchHelperTest, WordTest
tools/build_kbbi_db.py
CHANGELOG.md  LICENSES.md  README.md
```

Resource memakai awalan `asn_` untuk token desain ASN Suite.

## Build

Prasyarat: JDK 17, Android SDK Platform 34 dengan Build-Tools 34.0.0, dan Gradle 8.5. Siapkan `data.db.gz` seperti dijelaskan pada bagian [Format database](#format-database); tanpanya aplikasi tidak memiliki data untuk dicari.

```bash
gradle assembleDebug          # app/build/outputs/apk/debug/ASN KBBI v1.2.apk
gradle testDebugUnitTest
```

APK debug ditandatangani dengan debug keystore bawaan Android; saya tidak menyimpan keystore atau kata sandi di repositori.

**Catatan wrapper.** `gradle-wrapper.jar` berasal dari Gradle 2.10, sedangkan `gradle-wrapper.properties` menunjuk Gradle 8.5. Sebelum memakai `./gradlew`, wrapper perlu dibuat ulang dengan `gradle wrapper --gradle-version 8.5`.

Workflow CI (`build.yml`) berjalan pada *push* dan pemicu manual: build `assembleDebug` dengan JDK 17 dan Gradle 8.5, lalu mengunggah artifact `asn-kbbi-debug-apk` (30 hari). Saya tidak mengotomatiskan rilis atau publikasi. Keystore debug dibuat baru pada tiap run, sehingga tanda tangan APK antar-run berbeda; copot versi lama sebelum memasang yang baru.

## Batasan yang diketahui

- Bila text-to-speech tidak tersedia, mengetuk kata tidak menghasilkan suara dan tidak ada pesan.
- `sqliteassethelper` tidak lagi dipelihara (rilis terakhir 2014).

## Lisensi

Saya belum menetapkan lisensi terbuka untuk karya ASN Studio; seluruh hak dicadangkan.

- **Karya saya** (kode baru dan kustomisasi): © 2026 Alpi Sukrian Nasution, ASN Studio.
- **Proyek asal** (dasar tata letak tampilan): Kamus-Inggris-Indonesia oleh abdularis. Hak atas bagian yang diturunkan darinya tetap pada pemilik aslinya.
- **Komponen pihak ketiga**: lisensinya masing-masing.

Rincian: [LICENSES.md](LICENSES.md). Riwayat perubahan: [CHANGELOG.md](CHANGELOG.md).
