# Privacy Policy — FXPouch (Indonesian Translation)

# Kebijakan Privasi — FXPouch

**Terakhir Diperbarui:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, United Kingdom  
**ID Paket:** `com.northfield.fxpouch`

## 1. Penyimpanan Lokal Offline-First
FXPouch dirancang untuk beroperasi sepenuhnya secara offline. Semua perjalanan, amplop mata uang, override kurs, perhitungan penarikan ATM, dan buku besar pengeluaran disimpan secara lokal di perangkat Anda di dalam database Android Room yang dienkripsi saat istirahat dan preferensi Jetpack DataStore.

## 2. Izin yang Digunakan
- **Kamera (`android.permission.CAMERA`):** Digunakan secara ketat saat Anda membuka Pemindai Resi & Slip ATM Pro opsional untuk memotret resi kertas atau slip ATM. Gambar diproses sesuai permintaan dan tidak diunggah kecuali Anda memicu ekstraksi Gemini AI.
- **Internet (`android.permission.INTERNET`):** Digunakan secara ketat untuk verifikasi Google Play Billing opsional, ekstraksi resi Gemini 2.5 Flash opsional, dan Google Sign-In / cadangan Cloud Firestore opsional.

## 3. Akun & Sinkronisasi Cloud Opsional
Anda tidak memerlukan akun untuk menggunakan FXPouch. Jika Anda memilih untuk ikut serta dalam Google Sign-In di dalam **Pengaturan & Vault Cloud**, FXPouch menggunakan Google Credential Manager dan Firebase Authentication (tenant terisolasi `fx-pouch-gikgq`) untuk mengautentikasi akun Anda dan menyimpan cadangan pribadi Anda di bawah `/users/{uid}` di Cloud Firestore (`fx-pouch`). Tidak ada pengguna lain yang dapat membaca atau menulis catatan Anda.

## 4. Ekstraksi Resi AI
Ketika Anda secara eksplisit mengetuk **Tangkap & Pindai Resi** atau **Ekstrak Bidang Terstruktur** sebagai pengguna Pro, gambar atau teks resi dikirim ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak bidang pedagang, mata uang, total, pajak/tip, dan biaya ATM. FXPouch tidak menggunakan resi Anda untuk penargetan iklan.

## 5. Ekspor, Retensi & Penghapusan Data
Anda dapat mengekspor data Anda sebagai CSV, JSON, atau PDF kapan saja, menghapus perjalanan atau pengeluaran individual secara lokal, atau keluar dan meminta penghapusan cadangan cloud dengan menghubungi `maanindersinghsidhu@gmail.com`.

## 6. Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data, hubungi **Northfield Software LTD** di `maanindersinghsidhu@gmail.com`.
