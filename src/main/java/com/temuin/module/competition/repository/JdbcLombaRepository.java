package com.temuin.module.competition.repository;

import com.temuin.config.DatabaseConnection;
import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.service.LombaException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Implementasi LombaRepository untuk tabel info_lomba di PostgreSQL.
// Semua query SQL modul ini hanya ada di class ini.
public class JdbcLombaRepository implements LombaRepository {

    private static final String SELECT =
            "SELECT id, admin_id, judul, deskripsi, kategori, tanggal_penutupan, poster, link_detail "
            + "FROM info_lomba ";

    @Override
    public List<InfoLomba> findAll() {
        return query(SELECT + "ORDER BY tanggal_penutupan ASC", null);
    }

    @Override
    public InfoLomba findById(int id) {
        String sql = SELECT + "WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new LombaException("Gagal membaca data lomba.", e);
        }
        return null;
    }

    @Override
    public List<InfoLomba> searchByJudul(String keyword) {
        // ILIKE: tidak membedakan huruf besar/kecil
        return query(SELECT + "WHERE judul ILIKE ? ORDER BY tanggal_penutupan ASC",
                "%" + keyword + "%");
    }

    @Override
    public InfoLomba save(InfoLomba lomba) {
        if (lomba.isBaru()) {
            return insert(lomba);
        } else {
            return update(lomba);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM info_lomba WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int jumlah = ps.executeUpdate();
            if (jumlah == 0) {
                throw new LombaException("Lomba dengan ID " + id + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new LombaException("Gagal menghapus data lomba.", e);
        }
    }

    private InfoLomba insert(InfoLomba lomba) {
        String sql = "INSERT INTO info_lomba "
                + "(admin_id, judul, deskripsi, kategori, tanggal_penutupan, poster, link_detail) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (lomba.getAdminId() != null) {
                ps.setInt(1, lomba.getAdminId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            isiKolomData(ps, lomba, 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return lomba.denganId(keys.getInt("id"));
                }
            }
            throw new LombaException("ID lomba baru tidak diterima dari database.");
        } catch (SQLException e) {
            throw new LombaException("Gagal menyimpan data lomba.", e);
        }
    }

    private InfoLomba update(InfoLomba lomba) {
        String sql = "UPDATE info_lomba SET judul = ?, deskripsi = ?, kategori = ?, "
                + "tanggal_penutupan = ?, poster = ?, link_detail = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiKolomData(ps, lomba, 1);
            ps.setInt(7, lomba.getId());
            int jumlah = ps.executeUpdate();
            if (jumlah == 0) {
                throw new LombaException("Lomba dengan ID " + lomba.getId() + " tidak ditemukan.");
            }
            return lomba;
        } catch (SQLException e) {
            throw new LombaException("Gagal mengubah data lomba.", e);
        }
    }

    // Mengisi 6 kolom data mulai dari tanda tanya ke-"mulai"
    private void isiKolomData(PreparedStatement ps, InfoLomba lomba, int mulai) throws SQLException {
        ps.setString(mulai, lomba.getJudul());
        ps.setString(mulai + 1, lomba.getDeskripsi());
        ps.setString(mulai + 2, lomba.getKategori());
        ps.setDate(mulai + 3, Date.valueOf(lomba.getTanggalPenutupan()));
        ps.setString(mulai + 4, lomba.getPoster());
        ps.setString(mulai + 5, lomba.getLinkDetail());
    }

    // parameter boleh null kalau query tidak punya tanda tanya
    private List<InfoLomba> query(String sql, String parameter) {
        List<InfoLomba> hasil = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(fromRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new LombaException("Gagal membaca data lomba.", e);
        }
        return hasil;
    }

    // Mengubah satu baris hasil query menjadi satu objek InfoLomba
    private InfoLomba fromRow(ResultSet rs) throws SQLException {
        Integer adminId = rs.getInt("admin_id");
        if (rs.wasNull()) {
            adminId = null; // admin_id boleh kosong
        }
        return new InfoLomba(
                rs.getInt("id"),
                adminId,
                rs.getString("judul"),
                rs.getString("deskripsi"),
                rs.getString("kategori"),
                rs.getDate("tanggal_penutupan").toLocalDate(),
                rs.getString("poster"),
                rs.getString("link_detail"));
    }
}