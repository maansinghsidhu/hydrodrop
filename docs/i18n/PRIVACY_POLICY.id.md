# Kebijakan Privasi — HydroDrop

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**Kebijakan Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Arsitektur Offline-First
HydroDrop melakukan semua konversi permintaan WSFU/DFU IPC/UPC, perhitungan kehilangan gesekan pipa Hazen-Williams, ekspor CSV/PDF, dan penyimpanan database Room lokal langsung di perangkat Anda tanpa masuk wajib dan tanpa SDK iklan pihak ketiga.

## 2. Sinkronisasi Cloud Opsional &amp; Fitur AI (Pro)
- **Google Sign-In &amp; Cloud Firestore:** Jika Anda secara opsional masuk melalui Google Credential Manager, HydroDrop menyimpan pekerjaan hidrolik tersimpan Anda di database tenant terisolasi (`hydrodrop`) yang dicakupkan secara eksklusif ke ID pengguna Anda (`/users/{uid}/...`).
- **Ekstraktor Sketsa &amp; Spesifikasi AI:** Ketika Anda memilih untuk menganalisis sketsa notepad atau catatan spesifikasi dengan Firebase AI Logic (`gemini-2.5-flash`), hanya gambar/teks yang Anda pilih untuk permintaan tersebut yang dikirimkan melalui TLS untuk menghasilkan jumlah fixture terstruktur.
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses secara aman oleh Google Play. HydroDrop tidak mengumpulkan atau menyimpan nomor kartu pembayaran.

## 3. Izin &amp; Penghapusan Data
HydroDrop meminta nol izin runtime sensitif (seperti kamera, kontak, atau lokasi) dan menggunakan Pemilih Foto Android yang menjaga privasi untuk impor sketsa opsional. Anda dapat menghapus pekerjaan lokal di dalam aplikasi kapan saja atau meminta penghapusan akun cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.