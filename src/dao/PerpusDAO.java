package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Buku;
import model.Peminjaman;

public class PerpusDAO {

    // READ: daftar buku
    public List<Buku> daftarBuku() throws SQLException {
        List<Buku> hasil = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM buku ORDER BY judul");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Buku(rs.getInt("id"), rs.getString("judul"),
                        rs.getString("penulis"), rs.getInt("stok")));
            }
        }
        return hasil;
    }

    // READ: riwayat pinjam milik satu anggota
    public List<Peminjaman> riwayat(String nim) throws SQLException {
        String sql = "SELECT p.id, p.buku_id, b.judul, p.tanggal_pinjam, p.tanggal_kembali "
                + "FROM peminjaman p JOIN buku b ON b.id = p.buku_id WHERE p.nim = ? ORDER BY p.id DESC";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Peminjaman(rs.getInt("id"), rs.getInt("buku_id"), rs.getString("judul"),
                            rs.getString("tanggal_pinjam"), rs.getString("tanggal_kembali")));
                }
            }
        }
        return hasil;
    }

    // CREATE + UPDATE dalam satu transaksi: stok berkurang dan data pinjam tersimpan
    public void pinjam(String nim, String nama, int bukuId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (jalankan(c, "UPDATE buku SET stok = stok - 1 WHERE id = ? AND stok > 0", bukuId) == 0) {
                    throw new SQLException("Stok buku habis");
                }
                jalankan(c, "INSERT INTO peminjaman (nim, nama, buku_id) VALUES (?, ?, ?)", nim, nama, bukuId);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // UPDATE: pengembalian buku
    public void kembalikan(int pinjamId, int bukuId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (jalankan(c, "UPDATE peminjaman SET tanggal_kembali = NOW() "
                        + "WHERE id = ? AND tanggal_kembali IS NULL", pinjamId) == 0) {
                    throw new SQLException("Buku sudah dikembalikan");
                }
                jalankan(c, "UPDATE buku SET stok = stok + 1 WHERE id = ?", bukuId);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // DELETE: hanya riwayat yang sudah dikembalikan
    public void hapusRiwayat(int pinjamId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            if (jalankan(c, "DELETE FROM peminjaman WHERE id = ? AND tanggal_kembali IS NOT NULL",
                    pinjamId) == 0) {
                throw new SQLException("Kembalikan buku dulu sebelum menghapus");
            }
        }
    }

    private int jalankan(Connection c, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) {
                ps.setObject(i + 1, nilai[i]);
            }
            return ps.executeUpdate();
        }
    }
}
