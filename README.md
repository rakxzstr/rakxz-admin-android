# RAKXZ ADMIN Android

Aplikasi Android WebView khusus dashboard admin RAKXZ STORE.

- Halaman awal: https://rakxzstore.netlify.app/admin
- Hanya membuka halaman dari host `rakxzstore.netlify.app`; tautan ke root situs diarahkan kembali ke `/admin`.
- Login memakai sistem website yang sudah ada. Tidak ada perubahan pada HTML/JS website, backend Netlify, atau database Supabase.
- Aplikasi memerlukan koneksi internet.
- `sessionStorage` website tetap mengikuti perilaku browser/WebView; aplikasi ini tidak menambahkan mekanisme login permanen.

## Membuat APK melalui GitHub Actions

1. Buat repository GitHub baru, misalnya `rakxz-admin-android`.
2. Upload seluruh isi folder project ini ke repository tersebut (folder `.github` juga harus ikut).
3. Buka tab **Actions** dan pilih **Build RAKXZ ADMIN APK**.
4. Tekan **Run workflow**. Tunggu sampai proses selesai.
5. Buka hasil workflow yang sukses, lalu unduh artifact **RAKXZ-ADMIN-APK**. Di dalam ZIP artifact terdapat `app-debug.apk`.
6. Pindahkan APK ke HP Android dan instal. Android mungkin meminta izin instalasi untuk aplikasi dari sumber tersebut.

APK yang dibuat workflow adalah debug APK untuk pengujian/pemakaian pribadi, belum ditandatangani dengan kunci rilis khusus.
