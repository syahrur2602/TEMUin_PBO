
package com.temuin.module.supervision.repository;

import com.temuin.config.DatabaseConnection;
import com.temuin.module.supervision.model.PengajuanBimbingan;
import com.temuin.module.supervision.model.StatusPengajuan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class JdbcPengajuanRepository implements PengajuanRepository {

    @Override
    public PengajuanBimbingan save(PengajuanBimbingan pengajuan) {

        String sql = """
            INSERT INTO pengajuan_bimbingan
            (tim_id, dosen_id, proposal, status)
            VALUES (?, ?, ?, ?)
            RETURNING id, created_at
            """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, pengajuan.getTimId());
            statement.setInt(2, pengajuan.getDosenId());
            statement.setString(3, pengajuan.getProposal());
            statement.setString(4, pengajuan.getStatus().getDatabaseValue());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    int id = result.getInt("id");
                    LocalDateTime createdAt = result.getTimestamp("created_at").toLocalDateTime();

                    return new PengajuanBimbingan(
                        id,
                        pengajuan.getTimId(),
                        pengajuan.getDosenId(),
                        pengajuan.getProposal(),
                        pengajuan.getStatus(),
                        createdAt
                    );
                }

                throw new SQLException("Data pengajuan gagal disimpan.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pengajuan.", e);
        }
    }

    @Override
    public PengajuanBimbingan findById(int id) {

        String sql = """
            SELECT *
            FROM pengajuan_bimbingan
            WHERE id = ?
            """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapResult(result);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari pengajuan.", e);
        }
    }

    @Override
    public ArrayList<PengajuanBimbingan> findByDosenId(int dosenId) {

        String sql = """
            SELECT *
            FROM pengajuan_bimbingan
            WHERE dosen_id = ?
            ORDER BY created_at DESC
            """;

        ArrayList<PengajuanBimbingan> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, dosenId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    daftar.add(mapResult(result));
                }
            }

            return daftar;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar pengajuan.", e);
        }
    }

    
    @Override
    public boolean updateStatus(PengajuanBimbingan pengajuan, int dosenId) {

        String sqlProfil = """
            SELECT status_bimbingan, kuota_bimbingan, kuota_terisi
            FROM profil_dosen
            WHERE user_id = ?
            FOR UPDATE
        """;

        String sqlPengajuan = """
            UPDATE pengajuan_bimbingan
            SET status = ?
            WHERE id = ?
            AND dosen_id = ?
            AND status IN ('pending', 'menunggu')
        """;

        String sqlKuota = """
            UPDATE profil_dosen
            SET kuota_terisi = kuota_terisi + 1
            WHERE user_id = ?
        """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // 1. Ambil dan kunci profil dosen
                try (PreparedStatement statement =
                        connection.prepareStatement(sqlProfil)) {

                    statement.setInt(1, dosenId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new IllegalStateException(
                                "Profil dosen tidak ditemukan."
                            );
                        }

                        String statusBimbingan =
                                result.getString("status_bimbingan");

                        int kuotaMaksimal =
                                result.getInt("kuota_bimbingan");

                        int kuotaTerisi =
                                result.getInt("kuota_terisi");

                        // 2. Validasi hanya ketika pengajuan diterima
                        if (pengajuan.getStatus() == StatusPengajuan.DITERIMA) {

                            if (!"terbuka".equalsIgnoreCase(statusBimbingan)) {
                                throw new IllegalStateException(
                                    "Dosen sedang menutup penerimaan bimbingan."
                                );
                            }

                            if (kuotaTerisi >= kuotaMaksimal) {
                                throw new IllegalStateException(
                                    "Kuota bimbingan dosen sudah penuh."
                                );
                            }
                        }
                    }
                }

                // 3. Update status pengajuan
                try (PreparedStatement statement =
                        connection.prepareStatement(sqlPengajuan)) {

                    statement.setString(
                        1, pengajuan.getStatus().getDatabaseValue()
                    );
                    statement.setInt(2, pengajuan.getId());
                    statement.setInt(3, dosenId);

                    int berhasil = statement.executeUpdate();

                    if (berhasil == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // 4. Tambah kuota hanya jika diterima
                if (pengajuan.getStatus() == StatusPengajuan.DITERIMA) {

                    try (PreparedStatement statement =
                            connection.prepareStatement(sqlKuota)) {

                        statement.setInt(1, dosenId);

                        if (statement.executeUpdate() == 0) {
                            throw new SQLException(
                                "Gagal memperbarui kuota dosen."
                            );
                        }
                    }
                }

                // 5. Simpan seluruh perubahan
                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal memperbarui status pengajuan.", e
            );
        }
    }


    private PengajuanBimbingan mapResult(ResultSet result) throws SQLException {

        return new PengajuanBimbingan(
            result.getInt("id"),
            result.getInt("tim_id"),
            result.getInt("dosen_id"),
            result.getString("proposal"),
            StatusPengajuan.fromDatabase(result.getString("status")),
            result.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
