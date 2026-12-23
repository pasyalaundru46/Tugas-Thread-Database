# Aplikasi Peminjaman Buku Perpustakaan (Thread & Database)

Nama: [isi nama]
NIM: [isi NIM]
Kelas: [isi kelas]

## Cara Menjalankan
1. Nyalakan MySQL, lalu import `database.sql`.
2. Copy MySQL Connector/J (`.jar`) ke folder `lib`.
3. VS Code: JAVA PROJECTS > Referenced Libraries > + > pilih `.jar`.
4. Jalankan `DBConnectTest.java`, lalu `MainApp.java`.

## Penerapan Materi
- DAO: `dao/PerpusDAO.java` (PreparedStatement, ResultSet, transaksi).
- CRUD: Create (pinjam), Read (buku, riwayat), Update (kembalikan, stok), Delete (riwayat).
- DB thread > invokeLater > GUI: `prosesDB` di `gui/PerpusFrame.java`.
- Tombol disable + label "Saving...": `prosesDB` dan `setSibuk`.
- Thread tambahan: `worker/CountdownWorker.java` (10 detik untuk konfirmasi).

## Skenario Uji
1. Masuk, pilih buku, Pinjam, Konfirmasi: stok berkurang.
2. Pinjam tanpa konfirmasi: batal setelah 10 detik.
3. Riwayat > Kembalikan: stok bertambah.
4. Hapus riwayat yang sudah dikembalikan.
5. Hapus riwayat yang belum dikembalikan: ditolak.
