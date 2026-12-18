package com.temuin.module.recruitment.service;

import com.temuin.module.recruitment.model.LamaranAnggota;
import com.temuin.module.recruitment.model.StatusLamaran;
import com.temuin.shared.model.TimLomba;
import com.temuin.module.recruitment.repository.RecruitmentRepository;

import java.sql.SQLException;
import java.util.List;

public class RecruitmentService {
    private final RecruitmentRepository repository;

    public RecruitmentService(){
        this.repository = new RecruitmentRepository();
    }

    public RecruitmentService(RecruitmentRepository repository) {
        this.repository = repository;
    }

    public List<TimLomba> getSemuaTim() throws SQLException {
        return repository.findAllTim();
    }

    public List<LamaranAnggota> getLamaranByTim(int timId) throws SQLException {
        return repository.findLamaranByTim(timId);
    }

    //validasi aturan bisnis sebelum lamaran diteruskan ke repository:
    //1. Tim harus ada dan berstatus open
    //2. Ketua tidak boleh melamar ke tim sendiri
    //3. Kandidat belum pernah melamar ke tim yang sama
    //4. Posisi yang dilamar belum terisi

    public void ajukanLamaran(LamaranAnggota lamaran) throws Exception {
        if (lamaran == null) {
            throw new IllegalArgumentException("Data lamaran tidak boleh kosong.");
        }
        if (lamaran.getPosisiDilamar() == null || lamaran.getPosisiDilamar().isBlank()) {
            throw new IllegalArgumentException("Posisi yang dilamar wajib dipilih.");
        }

        // Validasi status tim & ketua tim lewat repository
        repository.ajukanLamaran(lamaran);
    }

    //mengubah status lamaran(pending/diterima/ditolak)
    //Aturan transaksi, cek kuota, sinkronisasi anggota_tim, dan auto-close tim
    //tetap dieksekusi secara atomik (FOR UPDATE) di dalam RecruitmentRepository.

    public String prosesKeputusanLamaran(int lamaranId, int timId, StatusLamaran statusBaru) throws Exception {
        if (statusBaru == null) {
            throw new IllegalArgumentException("Status keputusan tidak boleh kosong.");
        }
        return repository.ubahStatusLamaran(lamaranId, timId, statusBaru);
    }
}
