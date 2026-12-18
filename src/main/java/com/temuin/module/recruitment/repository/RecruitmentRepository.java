package com.temuin.module.recruitment.repository;

import com.temuin.shared.model.KebutuhanRole;
import com.temuin.module.recruitment.model.LamaranAnggota;
import com.temuin.module.recruitment.model.StatusLamaran;
import com.temuin.shared.model.TimLomba;

import java.io.InputStream;
import java.sql.*;
import java.util.*;

public class RecruitmentRepository {
    private final String url;
    private final String user;
    private final String password;

    public RecruitmentRepository() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (Exception ignored) {
        }
        this.url = props.getProperty("db.url", "jdbc:postgresql://localhost:5432/temuin_db");
        this.user = props.getProperty("db.user", "postgres");
        this.password = props.getProperty("db.password", "");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public List<TimLomba> findAllTim() throws SQLException {
        List<TimLomba> list = new ArrayList<>();
        String sql = """
                SELECT t.*, u.nama AS nama_ketua,
                       (SELECT COUNT(*) FROM lamaran_anggota la WHERE la.tim_id = t.id AND LOWER(la.status) = 'diterima') AS jml_diterima
                FROM tim_lomba t
                JOIN users u ON t.ketua_id = u.id
                ORDER BY t.id ASC
                """;

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                TimLomba tim = new TimLomba();
                tim.setId(rs.getInt("id"));
                tim.setKetuaId(rs.getInt("ketua_id"));
                tim.setNamaKetua(rs.getString("nama_ketua"));
                tim.setNamaTim(rs.getString("nama_tim"));
                tim.setNamaLomba(rs.getString("nama_lomba"));
                tim.setKategori(rs.getString("kategori"));
                tim.setDeskripsi(rs.getString("deskripsi"));
                tim.setSkillsDibutuhkan(rs.getString("skills_dibutuhkan"));
                tim.setJumlahAnggota(rs.getInt("jumlah_anggota"));
                tim.setJumlahDiterima(rs.getInt("jml_diterima"));
                tim.setStatusTim(rs.getString("status_tim"));
                tim.setSudahDitinjau(rs.getBoolean("sudah_ditinjau"));

                java.sql.Date tgl = rs.getDate("tanggal_penutupan");
                if (tgl != null) {
                    tim.setTanggalPenutupan(tgl.toLocalDate());
                }

                // Petakan skills_dibutuhkan menjadi daftar KebutuhanRole dengan sisa kuota
                // aktual
                Set<String> roleTerisi = findRoleTerisi(conn, tim.getId());
                String rawSkills = tim.getSkillsDibutuhkan();
                if (rawSkills != null && !rawSkills.isBlank()) {
                    int idx = 1;
                    for (String s : rawSkills.split(",")) {
                        String clean = s.trim();
                        if (!clean.isEmpty()) {
                            int sudahTerisi = roleTerisi.contains(clean.toLowerCase()) ? 1 : 0;
                            KebutuhanRole role = new KebutuhanRole(clean, "", 1, sudahTerisi);
                            role.setId(idx++);
                            tim.tambahKebutuhanRole(role);
                        }
                    }
                }
                list.add(tim);
            }
        }
        return list;
    }

    private Set<String> findRoleTerisi(Connection conn, int timId) throws SQLException {
        Set<String> terisi = new HashSet<>();
        String sql = "SELECT DISTINCT TRIM(LOWER(posisi_dilamar)) FROM lamaran_anggota WHERE tim_id = ? AND LOWER(status) = 'diterima'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, timId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    terisi.add(rs.getString(1));
                }
            }
        }
        return terisi;
    }

    public List<LamaranAnggota> findLamaranByTim(int timId) throws SQLException {
        List<LamaranAnggota> list = new ArrayList<>();
        String sql = """
                SELECT la.*, u.nama AS nama_kandidat, pm.portofolio
                FROM lamaran_anggota la
                JOIN users u ON la.kandidat_id = u.id
                LEFT JOIN profil_mahasiswa pm ON u.id = pm.user_id
                WHERE la.tim_id = ?
                ORDER BY la.id ASC
                """;

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, timId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LamaranAnggota la = new LamaranAnggota();
                    la.setId(rs.getInt("id"));
                    la.setTimId(rs.getInt("tim_id"));
                    la.setKandidatId(rs.getInt("kandidat_id"));
                    la.setNamaKandidat(rs.getString("nama_kandidat"));
                    la.setPortofolioKandidat(rs.getString("portofolio"));
                    la.setPosisiDilamar(rs.getString("posisi_dilamar"));
                    la.setPesanLamaran(rs.getString("pesan_lamaran"));
                    la.setStatus(StatusLamaran.fromString(rs.getString("status")));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        la.setCreatedAt(ts.toLocalDateTime());
                    }
                    list.add(la);
                }
            }
        }
        return list;
    }

    public void ajukanLamaran(LamaranAnggota lamaran) throws Exception {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Validasi status tim & ketua
                try (PreparedStatement psTim = conn
                        .prepareStatement("SELECT status_tim, ketua_id FROM tim_lomba WHERE id = ? FOR UPDATE")) {
                    psTim.setInt(1, lamaran.getTimId());
                    try (ResultSet rs = psTim.executeQuery()) {
                        if (!rs.next())
                            throw new Exception("Tim lomba tidak ditemukan.");
                        if (!"open".equalsIgnoreCase(rs.getString("status_tim"))) {
                            throw new Exception("Lowongan tim ini sudah ditutup.");
                        }
                        if (rs.getInt("ketua_id") == lamaran.getKandidatId()) {
                            throw new Exception("Ketua tim tidak bisa melamar ke tim sendiri.");
                        }
                    }
                }

                // 2. Validasi duplikasi lamaran kandidat
                try (PreparedStatement psDup = conn.prepareStatement(
                        "SELECT COUNT(*) FROM lamaran_anggota WHERE tim_id = ? AND kandidat_id = ?")) {
                    psDup.setInt(1, lamaran.getTimId());
                    psDup.setInt(2, lamaran.getKandidatId());
                    ResultSet rs = psDup.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new Exception("Mahasiswa sudah pernah melamar ke tim ini.");
                    }
                }

                // 3. Validasi posisi belum terisi
                if (findRoleTerisi(conn, lamaran.getTimId()).contains(lamaran.getPosisiDilamar().toLowerCase())) {
                    throw new Exception("Posisi '" + lamaran.getPosisiDilamar() + "' sudah terisi.");
                }

                // 4. Simpan lamaran baru
                String sqlIns = "INSERT INTO lamaran_anggota (tim_id, kandidat_id, posisi_dilamar, pesan_lamaran, status, created_at) VALUES (?, ?, ?, ?, 'pending', NOW())";
                try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                    psIns.setInt(1, lamaran.getTimId());
                    psIns.setInt(2, lamaran.getKandidatId());
                    psIns.setString(3, lamaran.getPosisiDilamar());
                    psIns.setString(4, lamaran.getPesanLamaran());
                    psIns.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String ubahStatusLamaran(int lamaranId, int timId, StatusLamaran statusBaru) throws Exception {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int kuota = 0;
                try (PreparedStatement psTim = conn
                        .prepareStatement("SELECT jumlah_anggota FROM tim_lomba WHERE id = ? FOR UPDATE")) {
                    psTim.setInt(1, timId);
                    ResultSet rs = psTim.executeQuery();
                    if (!rs.next())
                        throw new Exception("Tim tidak ditemukan.");
                    kuota = rs.getInt("jumlah_anggota");
                }

                int kandidatId;
                String posisiAsli;
                StatusLamaran statusLama;
                try (PreparedStatement psLam = conn.prepareStatement(
                        "SELECT kandidat_id, posisi_dilamar, status FROM lamaran_anggota WHERE id = ? AND tim_id = ? FOR UPDATE")) {
                    psLam.setInt(1, lamaranId);
                    psLam.setInt(2, timId);
                    ResultSet rs = psLam.executeQuery();
                    if (!rs.next())
                        throw new Exception("Data lamaran tidak ditemukan.");
                    kandidatId = rs.getInt("kandidat_id");
                    posisiAsli = rs.getString("posisi_dilamar");
                    statusLama = StatusLamaran.fromString(rs.getString("status"));
                }

                if (statusLama != StatusLamaran.DITERIMA && statusBaru == StatusLamaran.DITERIMA) {
                    int diterimaSaatIni = countDiterima(conn, timId);
                    if (diterimaSaatIni >= kuota) {
                        throw new Exception("Kuota tim sudah penuh (" + diterimaSaatIni + "/" + kuota + ").");
                    }
                    if (findRoleTerisi(conn, timId).contains(posisiAsli.trim().toLowerCase())) {
                        throw new Exception("Posisi '" + posisiAsli + "' sudah terisi oleh anggota lain.");
                    }
                }

                // Update lamaran_anggota
                try (PreparedStatement psUpd = conn
                        .prepareStatement("UPDATE lamaran_anggota SET status = ? WHERE id = ?")) {
                    psUpd.setString(1, statusBaru.getDbValue());
                    psUpd.setInt(2, lamaranId);
                    psUpd.executeUpdate();
                }

                // Sinkronkan ke tabel anggota_tim
                if (statusBaru == StatusLamaran.DITERIMA) {
                    try (PreparedStatement psCek = conn
                            .prepareStatement("SELECT id FROM anggota_tim WHERE tim_id = ? AND user_id = ?")) {
                        psCek.setInt(1, timId);
                        psCek.setInt(2, kandidatId);
                        if (!psCek.executeQuery().next()) {
                            try (PreparedStatement psIns = conn.prepareStatement(
                                    "INSERT INTO anggota_tim (tim_id, user_id, peran_di_tim, bergabung_pada) VALUES (?, ?, ?, NOW())")) {
                                psIns.setInt(1, timId);
                                psIns.setInt(2, kandidatId);
                                psIns.setString(3, posisiAsli);
                                psIns.executeUpdate();
                            }
                        }
                    }
                } else {
                    try (PreparedStatement psDel = conn
                            .prepareStatement("DELETE FROM anggota_tim WHERE tim_id = ? AND user_id = ?")) {
                        psDel.setInt(1, timId);
                        psDel.setInt(2, kandidatId);
                        psDel.executeUpdate();
                    }
                }

                // Sinkronkan status_tim ('closed' jika penuh, 'open' jika masih ada slot)
                int totalDiterima = countDiterima(conn, timId);
                String statusTimBaru = (totalDiterima >= kuota) ? "closed" : "open";
                try (PreparedStatement psUpdTim = conn
                        .prepareStatement("UPDATE tim_lomba SET status_tim = ? WHERE id = ?")) {
                    psUpdTim.setString(1, statusTimBaru);
                    psUpdTim.setInt(2, timId);
                    psUpdTim.executeUpdate();
                }

                conn.commit();
                return "Keputusan disimpan (" + totalDiterima + "/" + kuota + " diterima). Status tim: "
                        + statusTimBaru.toUpperCase();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private int countDiterima(Connection conn, int timId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM lamaran_anggota WHERE tim_id = ? AND LOWER(status) = 'diterima'")) {
            ps.setInt(1, timId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
