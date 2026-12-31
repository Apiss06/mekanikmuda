# Mekanik Muda - Aplikasi Manajemen Bengkel

Kelompok Muda : 25120035 M.Nafis Alfarisy 
                25120012 Rizqi Amal Firdausy
                25120013 Intan Nur Sholehah
                25120024 khumaidi abdillah

Aplikasi desktop Java Swing dan MySQL untuk mencatat servis motor, stok sparepart, dan jadwal ganti oli.

## Fitur

- CRUD pelanggan, motor, dan sparepart
- Transaksi servis dengan struk berkas teks
- Riwayat servis berdasarkan plat nomor
- Stok masuk, keluar, koreksi, dan penanda stok menipis
- Pengingat ganti oli melalui WhatsApp

## Cara menjalankan

1. Buka folder ini di NetBeans (JDK 25).
2. Nyalakan MySQL di XAMPP, lalu import `database.sql` lewat phpMyAdmin (database `bengkel`).
3. Tambahkan driver di folder `lib/` ke Libraries proyek.
4. Jalankan `MainApp.java` sebagai aplikasi GUI.
