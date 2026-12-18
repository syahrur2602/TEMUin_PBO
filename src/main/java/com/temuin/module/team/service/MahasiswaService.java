package com.temuin.module.team.service;

import com.temuin.module.team.model.MahasiswaOption;
import com.temuin.module.team.repository.MahasiswaRepository;

import java.sql.SQLException;
import java.util.List;

public class MahasiswaService {

    private final MahasiswaRepository mahasiswaRepository;

    public MahasiswaService(MahasiswaRepository mahasiswaRepository) {
        this.mahasiswaRepository = mahasiswaRepository;
    }

    public List<MahasiswaOption> daftarMahasiswa() {
        try {
            return mahasiswaRepository.findAll();
        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal mengambil daftar mahasiswa.", e
            );
        }
    }
}