<div align="center">

# 📚 Aplikasi Peminjaman Buku Perpustakaan — Thread & Database

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge)
![MySQL](https://img.shields.io/badge/Database-MySQL%20(JDBC)-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Thread](https://img.shields.io/badge/Concurrency-Thread%20%26%20ExecutorService-6DB33F?style=for-the-badge)
![Pattern](https://img.shields.io/badge/Pattern-DAO%20%2B%20Transaction-8A2BE2?style=for-the-badge)

**Aplikasi desktop Java Swing untuk meminjam dan mengembalikan buku, dengan akses database di background thread agar tampilan tetap responsif.**

[👤 Identitas](#-identitas-pembuat) • [✨ Fitur](#-fitur-utama) • [🧠 Konsep](#-konsep-pbo-yang-diterapkan) • [🔄 Alur](#-alur-multithreading--arsitektur) • [📁 Struktur](#-struktur-proyek) • [🗄️ Database](#️-skema-database) • [🚀 Cara Menjalankan](#-cara-menjalankan)

</div>

---

## 👤 Identitas Pembuat

| Keterangan | Detail |
| :--- | :--- |
| **Nama** | Muhammad Abdiel Pasya Laundru |
| **NIM** | `F1D02510080` |
| **Kelas** | [B] |
| **Mata Kuliah** | Pemrograman Berorientasi Objek (PBO) |

---

## 📖 Tentang Proyek

Studi kasus materi **Thread dan Database** pada Java, yang mencakup:

1. **MySQL Connector/J** sebagai Referenced Library.
2. **CRUD dengan DAO**: `Connection`, `PreparedStatement`, `ResultSet`, dan transaksi.
3. **Pola** `DB on a thread > SwingUtilities.invokeLater() > UI/GUI`.
4. **GUI dan thread**: `klik tombol > tombol disable > label "Saving…"`.

---

## ✨ Fitur Utama

- 🧑‍🎓 **Masuk Anggota:** validasi nama dan NIM sebelum daftar buku dimuat.
- 📚 **Daftar Buku:** menampilkan judul, penulis, dan stok dalam `JTable`.
- ⏱️ **Konfirmasi Pinjam:** hitung mundur **10 detik**. Jika habis, peminjaman dibatalkan.
- 💾 **Peminjaman:** stok berkurang dan data pinjam tersimpan dalam satu transaksi.
- 🔁 **Pengembalian:** tanggal kembali dicatat dan stok bertambah.
- 🗑️ **Hapus Riwayat:** hanya untuk buku yang sudah dikembalikan.
- ⏳ **Status Proses:** tombol nonaktif dengan label `Loading…`, `Saving…`, atau `Deleting…`.

---

## 🧠 Konsep PBO yang Diterapkan

| Konsep | Implementasi | File |
| :--- | :--- | :--- |
| **Encapsulation** | Model data berbentuk `record` | [Buku.java](src/model/Buku.java), [Peminjaman.java](src/model/Peminjaman.java) |
| **DAO + CRUD + Transaction** | `PreparedStatement`, `ResultSet`, `commit()`, `rollback()` | [PerpusDAO.java](src/dao/PerpusDAO.java), [DBUtil.java](src/dao/DBUtil.java) |
| **Runnable & Thread** | Hitung mundur konfirmasi | [CountdownWorker.java](src/worker/CountdownWorker.java) |
| **ExecutorService** | Query database di satu background thread | [PerpusFrame.java](src/gui/PerpusFrame.java) |
| **Swing GUI & Layout** | `CardLayout`, `BorderLayout`, `GridLayout`, `GridBagLayout` | [PerpusFrame.java](src/gui/PerpusFrame.java) |
| **Event Listener** | `ActionListener` dengan lambda | [PerpusFrame.java](src/gui/PerpusFrame.java) |

---

## 🔄 Alur Multithreading & Arsitektur

```mermaid
flowchart LR
    A[MainApp] --> B[PerpusFrame / EDT]
    B -->|disable tombol + label| C[dbThread]
    C --> D[PerpusDAO]
    D <--> E[(MySQL: perpustakaan)]
    C -->|invokeLater| B
    B -->|start| F[CountdownWorker]
    F -->|invokeLater| B
```

---

## 📁 Struktur Proyek

```text
├── lib/                  # MySQL Connector/J (.jar)
├── src/
│   ├── dao/              # DBUtil, PerpusDAO
│   ├── gui/              # PerpusFrame
│   ├── model/            # Buku, Peminjaman
│   ├── worker/           # CountdownWorker
│   ├── DBConnectTest.java
│   └── MainApp.java
├── database.sql
└── README.md
```

---

## 🗄️ Skema Database

Database: `perpustakaan`

| Tabel | Kolom |
| :--- | :--- |
| `buku` | `id` (PK), `judul`, `penulis`, `stok` |
| `peminjaman` | `id` (PK), `nim`, `nama`, `buku_id` (FK), `tanggal_pinjam`, `tanggal_kembali` |

---

## 🚀 Cara Menjalankan

### 1️⃣ Prasyarat
- JDK 17 atau lebih baru
- MySQL (misalnya melalui XAMPP)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) di folder `lib/`

### 2️⃣ Import Database
1. Nyalakan **Apache** dan **MySQL** di XAMPP.
2. Buka `http://localhost/phpmyadmin`.
3. Pilih **Import**, pilih `database.sql`, lalu klik **Import / Go**.

### 3️⃣ Compile & Run (PowerShell, di root proyek)

```powershell
javac --release 17 -cp "lib/*" -d bin -sourcepath src src/MainApp.java src/DBConnectTest.java
java -cp "bin;lib/*" DBConnectTest
java -cp "bin;lib/*" MainApp
```

---

## 🧪 Skenario Uji

| No | Langkah | Hasil yang Diharapkan |
| :-: | :--- | :--- |
| 1 | Pinjam lalu Konfirmasi | Stok berkurang |
| 2 | Pinjam tanpa konfirmasi | Batal setelah 10 detik |
| 3 | Kembalikan buku | Stok bertambah |
| 4 | Hapus riwayat yang sudah kembali | Data terhapus |
| 5 | Hapus riwayat yang belum kembali | Ditolak |
