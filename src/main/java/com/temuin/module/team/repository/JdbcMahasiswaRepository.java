package com.temuin.module.team.repository;

import com.temuin.config.DatabaseConnection;
import com.temuin.module.team.model.MahasiswaOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcMahasiswaRepository implements MahasiswaRepository {

    @Override
    public List<MahasiswaOption> findAll() throws SQLException {
        List<MahasiswaOption> daftarMahasiswa = new ArrayList<>();

        String sql = """
            SELECT u.id, u.nama
            FROM users u
            INNER JOIN profil_mahasiswa pm ON pm.user_id = u.id
            WHERE LOWER(u.role) = 'mahasiswa'
            ORDER BY u.id ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarMahasiswa.add(
                    new MahasiswaOption(
                        rs.getInt("id"),
                        rs.getString("nama")
                    )
                );
            }
        }

        return daftarMahasiswa;
    }
}