# Latihan TWK CPNS (Android 12+)

Aplikasi latihan Tes Wawasan Kebangsaan (TWK) SKD CPNS. Soal dibuat oleh Google Gemini.

## Fitur
- **Beranda**: daftar paket latihan (tiap paket 15 soal) + tombol **Generate Paket Baru**.
- **Generate paket**: aplikasi mengunduh 15 soal pilihan ganda (A-E) beserta pembahasan dari Gemini API, lalu menyimpannya di perangkat (bisa dikerjakan offline).
- **Latihan berulang sampai benar semua**: setelah 15 soal selesai, soal yang salah bisa diulang terus (**Ulangi soal yang salah**) sampai semuanya benar. Paket lalu ditandai **Tuntas**.
- **Menu samping (drawer)**: pilih sub materi TWK - Nasionalisme, Integritas, Bela Negara, Bahasa Indonesia, dan Pilar Negara (Pancasila, UUD 1945, NKRI, Bhinneka Tunggal Ika), atau Semua Sub Materi. Pilihan ini memfilter daftar paket dan menentukan topik saat generate.
- **Pengaturan**: isi API key Gemini sendiri (gratis di https://aistudio.google.com/apikey) dan nama model (bawaan `hydrogen`).

Target: Android 12 (minSdk 31) ke atas. Kotlin + Jetpack Compose.

## Cara mendapatkan APK

### Opsi A - Android Studio (paling mudah)
1. Pasang Android Studio (versi terbaru).
2. `File > Open` lalu pilih folder proyek ini, tunggu Gradle sync selesai.
3. Menu `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
4. APK ada di `app/build/outputs/apk/debug/app-debug.apk`. Salin ke HP lalu pasang (izinkan "pasang dari sumber tidak dikenal").

### Opsi B - GitHub Actions (tanpa memasang apa pun)
1. Buat repository GitHub baru, unggah seluruh isi folder ini (termasuk folder `.github`).
2. Buka tab **Actions** > workflow **Build APK** > **Run workflow** (atau otomatis berjalan saat push).
3. Setelah selesai, unduh artifact **TWK-CPNS-apk** (berisi `app-debug.apk`).

### Opsi C - Command line
Butuh JDK 17 dan Android SDK 34: `gradle assembleDebug`

## Cara pakai
1. Buka aplikasi > menu samping > **Pengaturan** > isi API key Gemini > **Simpan**.
2. Pilih sub materi di menu samping (atau biarkan Semua Sub Materi).
3. Tekan **Generate Paket Baru**, tunggu sekitar 10-40 detik, lalu ketuk paket untuk mulai latihan.

## Catatan
- API key disimpan lokal di perangkat dan hanya dikirim ke `generativelanguage.googleapis.com`.
- Soal dibuat AI, sehingga tetap perlu dicek kebenarannya terhadap sumber resmi untuk topik yang meragukan. Tiap soal disertai pembahasan singkat.
- Jika model bawaan tidak tersedia di akun Anda, ganti nama model di Pengaturan.
