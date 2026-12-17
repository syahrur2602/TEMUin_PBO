
package com.temuin.module.supervision.service;

import com.temuin.module.supervision.model.PengajuanBimbingan;
import com.temuin.module.supervision.repository.PengajuanRepository;
import com.temuin.module.supervision.model.NotifikasiBimbingan;
import com.temuin.module.supervision.model.NotifikasiDiterima;
import com.temuin.module.supervision.model.NotifikasiDitolak;

import java.util.ArrayList;

public class PengajuanService {

    private final PengajuanRepository repository;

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
    public NotifikasiBimbingan terimaPengajuan(int pengajuanId, int dosenId) {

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

        boolean berhasil = repository.updateStatus(pengajuan, dosenId);

        if (!berhasil) {
            throw new IllegalStateException(
                "Pengajuan gagal diterima atau sudah diproses."
            );
        }

        return new NotifikasiDiterima(pengajuanId);
    }

    // Menolak pengajuan
    public NotifikasiBimbingan tolakPengajuan(int pengajuanId, int dosenId) {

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

        boolean berhasil = repository.updateStatus(pengajuan, dosenId);

        if (!berhasil) {
            throw new IllegalStateException(
                "Pengajuan gagal ditolak atau sudah diproses."
            );
        }

        return new NotifikasiDitolak(pengajuanId);
    }
}
