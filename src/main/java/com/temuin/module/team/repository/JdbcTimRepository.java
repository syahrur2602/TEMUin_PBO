package com.temuin.module.team.repository;
import com.temuin.module.team.model.MahasiswaOption;
import com.temuin.config.DatabaseConnection;
// import com.temuin.module.team.model.StatusDibuka;
// import com.temuin.module.team.model.StatusDiblokir;
// import com.temuin.module.team.model.StatusDitutup;
import com.temuin.shared.model.TimLomba;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcTimRepository implements TimRepository {
      @Override
    public int save(TimLomba tim) throws SQLException {
        String sql = "INSERT INTO tim_lomba "
                + "(ketua_id, gambar, nama_lomba, nama_tim, deskripsi, "
                + "skills_dibutuhkan, jumlah_anggota, tanggal_penutupan, "
                + "status_tim, kategori, lomba_id, sudah_ditinjau) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            isiParameter(stmt, tim);
            stmt.executeUpdate();

            try (ResultSet result = stmt.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }
        throw new SQLException("ID tim baru tidak berhasil diperoleh.");
    }

    @Override
    public TimLomba findById(int id) throws SQLException {
        String sql = "SELECT t.*, u.nama AS nama_ketua "
                + "FROM tim_lomba t LEFT JOIN users u ON t.ketua_id = u.id "
                + "WHERE t.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TimLomba tim = mapTim(rs);
                    tim.setJumlahDiterima(countAnggotaDiterima(id));
                    return tim;
                }
            }
        }
        return null;
    }

    @Override
    public List<TimLomba> findByKetua(int ketuaId) throws SQLException {
        List<TimLomba> daftarTim = new ArrayList<>();

        String sql = "SELECT t.*, u.nama AS nama_ketua, "
                + "(SELECT COUNT(*) FROM lamaran_anggota la "
                + " WHERE la.tim_id = t.id "
                + " AND LOWER(la.status) = 'diterima') AS jumlah_diterima "
                + "FROM tim_lomba t LEFT JOIN users u ON t.ketua_id = u.id "
                + "WHERE t.ketua_id = ? ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ketuaId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TimLomba tim = mapTim(rs);
                    tim.setJumlahDiterima(rs.getInt("jumlah_diterima"));
                    daftarTim.add(tim);
                }
            }
        }
        return daftarTim;
    }
public boolean punyaTimAktif(int ketuaId) throws SQLException {
    String sql = """
        SELECT EXISTS (
            SELECT 1
            FROM tim_lomba
            WHERE ketua_id = ?
              AND LOWER(status_tim) = 'open'
        )
    """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, ketuaId);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getBoolean(1);
            }
        }
    }

    return false;
}
    @Override
    public void update(TimLomba tim) throws SQLException {
        String sql = "UPDATE tim_lomba SET gambar=?, nama_lomba=?, "
                + "nama_tim=?, deskripsi=?, skills_dibutuhkan=?, "
                + "jumlah_anggota=?, tanggal_penutupan=?, kategori=?, "
                + "lomba_id=?, status_tim=? WHERE id=? AND ketua_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tim.getGambar());
            stmt.setString(2, tim.getNamaLomba());
            stmt.setString(3, tim.getNamaTim());
            stmt.setString(4, tim.getDeskripsi());
            stmt.setString(5, tim.getSkillsDibutuhkan());
            stmt.setInt(6, tim.getJumlahAnggota());
            stmt.setDate(7, Date.valueOf(tim.getTanggalPenutupan()));
            stmt.setString(8, tim.getKategori());

            if (tim.getLombaId() > 0) {
                stmt.setInt(9, tim.getLombaId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }

            stmt.setString(10, tim.getStatusTim());
            stmt.setInt(11, tim.getId());
            stmt.setInt(12, tim.getKetuaId());

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Tim tidak ditemukan atau bukan milik ketua ini.");
            }
        }
    }

    @Override
    public void close(int timId) throws SQLException {
        String sql = "UPDATE tim_lomba SET status_tim='closed' WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, timId);
            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Tim tidak ditemukan.");
            }
        }
    }

    @Override
    public int countAnggotaDiterima(int timId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lamaran_anggota "
                + "WHERE tim_id=? AND LOWER(status)='diterima'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, timId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private void isiParameter(PreparedStatement stmt, TimLomba tim)
            throws SQLException {
        stmt.setInt(1, tim.getKetuaId());
        stmt.setString(2, tim.getGambar());
        stmt.setString(3, tim.getNamaLomba());
        stmt.setString(4, tim.getNamaTim());
        stmt.setString(5, tim.getDeskripsi());
        stmt.setString(6, tim.getSkillsDibutuhkan());
        stmt.setInt(7, tim.getJumlahAnggota());
        stmt.setDate(8, Date.valueOf(tim.getTanggalPenutupan()));
        stmt.setString(9, tim.getStatusTim());
        stmt.setString(10, tim.getKategori());

        if (tim.getLombaId() > 0) {
            stmt.setInt(11, tim.getLombaId());
        } else {
            stmt.setNull(11, Types.INTEGER);
        }
        stmt.setBoolean(12, tim.isSudahDitinjau());
    }

    private TimLomba mapTim(ResultSet rs) throws SQLException {
        TimLomba tim = new TimLomba();
        tim.setId(rs.getInt("id"));
        tim.setKetuaId(rs.getInt("ketua_id"));
        tim.setNamaKetua(rs.getString("nama_ketua"));
        tim.setGambar(rs.getString("gambar"));
        tim.setNamaLomba(rs.getString("nama_lomba"));
        tim.setNamaTim(rs.getString("nama_tim"));
        tim.setDeskripsi(rs.getString("deskripsi"));
        tim.setSkillsDibutuhkan(rs.getString("skills_dibutuhkan"));
        tim.setJumlahAnggota(rs.getInt("jumlah_anggota"));
        tim.setTanggalPenutupan(rs.getDate("tanggal_penutupan").toLocalDate());
        tim.setStatusTim(rs.getString("status_tim"));
        tim.setKategori(rs.getString("kategori"));
        tim.setLombaId(rs.getInt("lomba_id"));
        tim.setSudahDitinjau(rs.getBoolean("sudah_ditinjau"));
        return tim;
    }
   
public List<MahasiswaOption> getDaftarMahasiswa()
        throws SQLException {

    List<MahasiswaOption> daftar = new ArrayList<>();

    String sql = """
        SELECT u.id, u.nama
        FROM users u
        INNER JOIN profil_mahasiswa pm
            ON pm.user_id = u.id
        WHERE LOWER(u.role) = 'mahasiswa'
        ORDER BY u.id ASC
    """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            daftar.add(new MahasiswaOption(
                rs.getInt("id"),
                rs.getString("nama")
            ));
        }
    }

    return daftar;
}

}
