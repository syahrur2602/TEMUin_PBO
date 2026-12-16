
package com.temuin.module.supervision.service;

import com.temuin.module.supervision.model.PengajuanBimbingan;
import com.temuin.module.supervision.repository.PengajuanRepository;

import java.util.ArrayList;

public class PengajuanService {

    private PengajuanRepository repository;

    public PengajuanService(PengajuanRepository repository) {
        this.repository = repository;
    }

    // Mengajukan bimbingan
    public PengajuanBimbingan ajukanBimbingan(
            int timId,
            int dosenId,
            String proposal) {

        PengajuanBimbingan pengajuan =
                new PengajuanBimbingan(timId, dosenId, proposal);

        return repository.save(pengajuan);
    }

    // Mengambil daftar pengajuan milik dosen
    public ArrayList<PengajuanBimbingan> lihatPengajuan(int dosenId) {
        return repository.findByDosenId(dosenId);
    }

    // Menerima pengajuan
    public boolean terimaPengajuan(int pengajuanId, int dosenId) {

        PengajuanBimbingan pengajuan =
                repository.findById(pengajuanId);

        if (pengajuan == null) {
            throw new IllegalArgumentException(
                "Pengajuan tidak ditemukan."
            );
        }

        if (pengajuan.getDosenId() != dosenId) {
            throw new IllegalArgumentException(
                "Kamu tidak berhak memproses pengajuan ini."
            );
        }

        pengajuan.terima();

        return repository.updateStatus(pengajuan, dosenId);
    }

    // Menolak pengajuan
    public boolean tolakPengajuan(int pengajuanId, int dosenId) {

        PengajuanBimbingan pengajuan =
                repository.findById(pengajuanId);

        if (pengajuan == null) {
            throw new IllegalArgumentException(
                "Pengajuan tidak ditemukan."
            );
        }

        if (pengajuan.getDosenId() != dosenId) {
            throw new IllegalArgumentException(
                "Kamu tidak berhak memproses pengajuan ini."
            );
        }

        pengajuan.tolak();

        return repository.updateStatus(pengajuan, dosenId);
    }
}
