# Changelog

Versi mengikuti `versionName` pada `app/build.gradle`.

## [1.2] — 2026-12-03 (versionCode 3)

### Diperbaiki
- **Font tebal tampil sama dengan reguler.** Ketiga bobot Manrope dan family `manrope.xml` bergantung pada satu variable font (`manrope_vf.ttf`) dengan `fontVariationSettings`, yang sering diabaikan Android sehingga semua bobot jatuh ke 400. Kini tiap bobot memakai font statisnya sendiri (`manrope_static_{regular,semibold,bold}.ttf`, diturunkan dari variable font yang sama); `fontVariationSettings` dan `manrope_vf.ttf` dihapus. Nama resource tidak berubah.
- Tabel nama dan penanda gaya pada font statis disesuaikan dengan bobotnya.
- `CustomTypefaceSpan` mereset `setFakeBoldText(false)` agar teks Bold asli tidak ditebalkan lagi secara buatan.

### Diubah
- Ripple lebih halus: `res/color/asn_ripple.xml` (10% saat ditekan/fokus, 6% saat hover; sebelumnya 14%); `asn_state_pressed` turun ke 10%; ripple tombol ikon dibatasi mask lingkaran 40 dp; `asn_item_ripple` memakai warna yang sama.
- Ukuran APK bertambah sekitar 65 KB sebelum kompresi.
- Versi 1.2; APK `ASN KBBI v1.2.apk`.

### Catatan upgrade
- Application ID tidak berubah, sehingga 1.2 dipasang sebagai pembaruan dari 1.1 selama tanda tangan APK sama. APK debug dari CI memakai keystore baru tiap run; bila pembaruan gagal, copot versi lama terlebih dahulu. Skema database tidak berubah.

## [1.1] — 2026-12-03 (versionCode 2)

### Diubah
- **Tipografi**
  - Judul "KBBI" di toolbar 20 → 24 sp, tepat di tengah; `Toolbar` diganti `TextView` selebar layar agar posisi tengah tidak dipengaruhi inset `Toolbar`.
  - Kata utama 24 → 18 sp; kolom pencarian dan placeholder 16 → 18 sp; arti dan sub-section 16 → 14,5 sp (label nomor/butir pada `ResultFormatter` disesuaikan).
  - Heading sub-section memakai teks normal berbobot tebal dengan letter spacing 0.
  - Token dan style tipografi diganti nama menurut perannya: `asn_text_app_title`, `asn_text_headword`, `asn_text_input`, `asn_text_definition` (dan style `ASN.Text.*`), menggantikan `asn_text_title_l`, `asn_text_headline_m`, `asn_text_body_l`.
- Kursor kolom pencarian memakai token `asn_cursor` (merujuk `asn_text_primary`).
- Ikon: foreground `#F2F3F5`, background `#1C1D21`, pada seluruh path, ikon bulat, lapisan monokrom, dan splash.
- Identitas diubah menjadi ASN KBBI (sebelumnya "Alpi's KBBI"), di bawah ASN Studio dan ASN Suite; didefinisikan di `app/build.gradle` dan masuk ke manifest sebagai `<meta-data>`.
- Application ID dan namespace `com.alpisukriannasution.alpiskbbi` → `com.asnstudio.asnkbbi`; package Java dipindahkan. Artifact CI `asn-kbbi-debug-apk`; APK `ASN KBBI v1.1.apk`.
- `LICENSES.md` dilengkapi atribusi proyek asal (Kamus-Inggris-Indonesia, abdularis) dan pernyataan karya baru.

### Catatan upgrade
- Karena application ID berubah, Android memperlakukan 1.1 sebagai aplikasi baru; versi 1.0 tetap terpasang berdampingan sampai dicopot manual. Data kamus disalin ulang pada peluncuran pertama.

## [1.0]

Rilis awal (versionCode 1) sebagai "Alpi's KBBI": pencarian langsung, entri terstruktur (definisi, contoh, turunan), dan ucapan kata.
