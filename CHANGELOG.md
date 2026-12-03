# Changelog

Semua perubahan penting pada ASN KBBI dicatat di berkas ini.
Versi mengikuti `versionName` pada `app/build.gradle`.

## [1.2] — 2026-12-03

versionCode 3.

### Diperbaiki

- **Font tebal tampil sama dengan font reguler.** Penyebabnya: ketiga bobot Manrope (`manrope_regular`, `manrope_semibold`, `manrope_bold`) dan family `manrope.xml` semuanya mengandalkan satu variable font (`manrope_vf.ttf`) dengan `fontVariationSettings`, yang sering diabaikan Android sehingga semua bobot jatuh ke 400. Kini setiap bobot memakai berkas font statisnya sendiri (`manrope_static_regular.ttf`, `manrope_static_semibold.ttf`, `manrope_static_bold.ttf`, diturunkan dari variable font yang sama) dan `fontVariationSettings` dihapus. Nama resource `@font/manrope`, `manrope_regular`, `manrope_semibold`, dan `manrope_bold` tidak berubah, jadi style dan kode (`Fonts`, `ResultFormatter`) tidak perlu diubah. `manrope_vf.ttf` dihapus.
- Tabel nama dan penanda gaya (bold/regular) pada font statis dirapikan agar sesuai bobotnya.
- `CustomTypefaceSpan` kini mereset `setFakeBoldText(false)` sehingga teks yang memakai Bold asli tidak ditebalkan lagi secara buatan.

### Diubah

- **Ripple lebih halus.** Warna ripple dipindah ke `res/color/asn_ripple.xml` (state list: 10% saat ditekan/fokus, 6% saat hover; sebelumnya 14%). `asn_state_pressed` juga diturunkan ke 10%. Ripple tombol ikon (`asn_icon_button`) kini dibatasi mask lingkaran 40 dp, bukan ripple tanpa batas berradius 20 dp; `asn_item_ripple` (baris daftar) memakai warna ripple yang sama.
- Ukuran APK bertambah sekitar 65 KB sebelum kompresi (tiga font statis ±145 KB menggantikan satu variable font ±79 KB).
- **Metadata dan dokumentasi**: `versionName` 1.2, `versionCode` 3; nama berkas APK menjadi `ASN KBBI v1.2.apk`. README dan `LICENSES.md` (nama berkas dan catatan modifikasi font) diperbarui.

### Catatan upgrade

- Application ID tidak berubah (`com.asnstudio.asnkbbi`), jadi 1.2 dipasang sebagai pembaruan dari 1.1 selama tanda tangan APK sama (APK debug dari CI memakai keystore yang dibuat baru tiap run; bila gagal memperbarui, copot pemasangan lama dulu). Database tidak berubah.

## [1.1] — 2026-12-03

versionCode 2.

### Diubah

- **Tipografi**
  - Tulisan "KBBI" di toolbar: 20 sp → 24 sp, dan diposisikan tepat di tengah (horizontal dan vertikal). `Toolbar` diganti `TextView` biasa selebar layar supaya posisi tengah tidak terpengaruh perilaku internal `Toolbar` (inset konten, area menu/navigasi).
  - Kata utama (headword): 24 sp → 18 sp.
  - Kolom pencarian, termasuk placeholder: 16 sp → 18 sp. Teks yang diketik ikut berukuran 18 sp karena placeholder dan teks ketikan memakai satu ukuran pada `EditText`.
  - Arti dan seluruh sub-section: 16 sp → 14,5 sp. Ukuran label nomor/butir pada `ResultFormatter` disesuaikan agar indentasi tetap sejajar.
  - Sub-section-heading (`Definisi`, `Contoh`, `Turunan`, dst.): jarak antarkarakter dihilangkan (letter spacing 0) dan memakai teks normal dengan weight tebal (bold) supaya berbeda jelas dari teks definisi.
  - Token dan style tipografi diganti nama menurut perannya: `asn_text_app_title`, `asn_text_headword`, `asn_text_input`, `asn_text_definition` (dan style `ASN.Text.AppTitle`, `.Headword`, `.Input`, `.Definition`), menggantikan `asn_text_title_l`, `asn_text_headline_m`, `asn_text_body_l` (dan style `ASN.Text.Title.L`, `.Headline.M`, `.Body.L`).
- **Kursor** kolom pencarian memakai token baru `asn_cursor` yang merujuk ke warna teks utama (`asn_text_primary`).
- **Ikon aplikasi**: foreground `#F2F3F5`, background `#1C1D21`, diterapkan pada seluruh path ikon, ikon bulat, lapisan monokrom, dan layar splash.
- **Identitas dan metadata**
  - Nama aplikasi: ASN KBBI (sebelumnya "Alpi's KBBI").
  - Pengembang: Alpi Sukrian Nasution; perusahaan: ASN Studio; suite: ASN Suite. Nilai ini didefinisikan di `app/build.gradle` dan ikut masuk ke `AndroidManifest.xml` hasil build sebagai `<meta-data>`.
  - Application ID dan namespace: `com.asnstudio.asnkbbi` (sebelumnya `com.alpisukriannasution.alpiskbbi`). Package Java dipindahkan ke `com.asnstudio.asnkbbi`.
  - Nama proyek Gradle: "ASN KBBI". Nama *artifact* CI: `asn-kbbi-debug-apk`.
  - Nama berkas APK hasil build: `ASN KBBI v1.1.apk`.
- **Dokumentasi**: LICENSES.md memuat atribusi proyek asal (fork dari [Kamus-Inggris-Indonesia](https://github.com/abdularis/Kamus-Inggris-Indonesia) oleh abdularis) beserta status lisensinya, dan pernyataan karya baru Alpi Sukrian Nasution. README diperbarui, termasuk koreksi nama berkas workflow CI (`build.yml`).

### Catatan upgrade

- Karena application ID berubah, Android memperlakukan ASN KBBI 1.1 sebagai aplikasi **baru**, bukan pembaruan dari 1.0. Versi 1.0 tidak tergantikan otomatis dan tetap terpasang berdampingan sampai dicopot manual. Database kamus disalin ulang pada peluncuran pertama (±35 MB).

## [1.0]

Rilis awal (versionCode 1), bernama "Alpi's KBBI". Kamus Besar Bahasa Indonesia luring dengan pencarian langsung, entri terstruktur (definisi, contoh, turunan), dan ucapan kata. Daftar fitur lengkap ada di README.
