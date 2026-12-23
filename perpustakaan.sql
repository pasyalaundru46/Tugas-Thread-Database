CREATE DATABASE IF NOT EXISTS perpustakaan;
USE perpustakaan;
CREATE TABLE IF NOT EXISTS buku (
    id INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(150) NOT NULL UNIQUE,
    penulis VARCHAR(100) NOT NULL,
    stok INT NOT NULL
);
CREATE TABLE IF NOT EXISTS peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nim VARCHAR(30) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    buku_id INT NOT NULL,
    tanggal_pinjam TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tanggal_kembali DATETIME NULL,
    FOREIGN KEY (buku_id) REFERENCES buku(id)
);
INSERT IGNORE INTO buku (judul, penulis, stok) VALUES
('Pemrograman Java', 'Abdul Kadir', 3),
('Basis Data', 'Fathansyah', 2),
('Algoritma dan Pemrograman', 'Rinaldi Munir', 4),
('Jaringan Komputer', 'Andrew Tanenbaum', 1);
