# README — FXPouch (Indonesian Translation)

# FXPouch — Buku Besar Perjalanan & ATM-Fee Amplop Kas/Kartu Multi-Mata Uang Offline

**FXPouch** (`com.northfield.fxpouch`) adalah anggaran perjalanan Android offline-first dan buku besar valuta asing yang dibangun dengan Kotlin dan Jetpack Compose. Aplikasi ini memisahkan kantong uang tunai fisik dari amplop kartu, mengamortisasi biaya tetap dan persentase ATM ke dalam tingkat pengeluaran lokal sebenarnya, dan mengekspos markup Konversi Mata Uang Dinamis (DCC) tersembunyi di terminal bandara dan ATM.

## Fitur Utama

### Gratis Selamanya (100% Offline, Tanpa Iklan, Tanpa Login Wajib)
- **Perjalanan Tak Terbatas & Amplop Multi-Mata Uang:** Lacak kantong uang tunai fisik berdampingan dengan amplop kartu debit/kredit di 20+ mata uang.
- **Amortisasi Biaya ATM:** Lipat biaya tetap ATM dan persentase FX bank langsung ke dalam kurs efektif penukaran kantong tunai Anda.
- **Dial Markup DCC Langsung:** Bandingkan penawaran mata uang asal dari terminal pembayaran terhadap kurs pasar-tengah untuk menemukan spread tersembunyi sebelum mengetuk **Bayar dalam Mata Uang Lokal**.
- **Runway Harian Sadar Zona Waktu:** Hitung tunjangan mata uang lokal harian dan sisa hari runway di zona waktu tujuan Anda.
- **Superpower Native Android:** Widget Layar Beranda Glance untuk tunjangan lokal hari ini + Ubin Pengaturan Cepat (**Catatan FX Cepat**) + Pintasan Aplikasi.
- **Portabilitas CSV & JSON Gratis:** Ekspor buku besar CSV yang aman untuk formula dan cadangan JSON kapan saja.

### FXPouch Pro (Peningkatan Opsional)
- **OCR Resi & Slip ATM Multilingual Gemini 2.5 Flash:** Pindai resi kertas asing dan slip ATM melalui CameraX ke dalam bidang mata uang, pedagang, pajak/tip, dan biaya ATM terstruktur.
- **Sinkronisasi Cloud Multi-Perangkat Terenkripsi:** Masuk Google opsional dan cadangan Cloud Firestore terisolasi penyewa.
- **Laporan Audit & Penggantian Biaya PDF Bermerk:** Hasilkan laporan audit FX PDF multi-halaman untuk penggantian klien atau pemberi kerja.

## Garansi Privasi

| Garansi | Detail |
| :--- | :--- |
| Inti Offline-First | Berfungsi di pesawat dan tanpa roaming seluler |
| Tanpa Iklan & Pelacak | Tidak ada jaringan iklan pihak ketiga atau pembuatan profil perilaku |
| Sinkronisasi Cloud Opsional | Masuk bersifat opsional ketat; data tetap lokal secara default |
| Keamanan Formula CSV | Mencegah sel awal `=`, `+`, `-`, `@`, `\t`, `\r` |

## Bangun Dari Sumber

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Dilisensikan di bawah [Apache License 2.0](LICENSE).
