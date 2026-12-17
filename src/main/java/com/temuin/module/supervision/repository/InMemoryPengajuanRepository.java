
package com.temuin.module.supervision.repository;

import com.temuin.module.supervision.model.PengajuanBimbingan;
import com.temuin.module.supervision.model.StatusPengajuan;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class InMemoryPengajuanRepository implements PengajuanRepository {

    private ArrayList<PengajuanBimbingan> daftarPengajuan =
            new ArrayList<>();

    private int nextId = 1;

    @Override
    public PengajuanBimbingan save(PengajuanBimbingan pengajuan) {

        PengajuanBimbingan dataBaru = new PengajuanBimbingan(
                nextId++,
                pengajuan.getTimId(),
                pengajuan.getDosenId(),
                pengajuan.getProposal(),
                StatusPengajuan.MENUNGGU,
                LocalDateTime.now()
        );

        daftarPengajuan.add(dataBaru);

        return dataBaru;
    }

    @Override
    public PengajuanBimbingan findById(int id) {

        for (PengajuanBimbingan pengajuan : daftarPengajuan) {

            if (pengajuan.getId() == id) {
                return pengajuan;
            }
        }

        return null;
    }

    @Override
    public ArrayList<PengajuanBimbingan> findByDosenId(int dosenId) {

        ArrayList<PengajuanBimbingan> hasil = new ArrayList<>();

        for (PengajuanBimbingan pengajuan : daftarPengajuan) {

            if (pengajuan.getDosenId() == dosenId) {
                hasil.add(pengajuan);
            }
        }

        return hasil;
    }

    @Override
    public boolean updateStatus(
            PengajuanBimbingan pengajuan,
            int dosenId) {

        PengajuanBimbingan dataLama = findById(pengajuan.getId());

        if (dataLama == null) {
            return false;
        }

        if (dataLama.getDosenId() != dosenId) {
            return false;
        }

        for (int i = 0; i < daftarPengajuan.size(); i++) {

            if (daftarPengajuan.get(i).getId() == pengajuan.getId()) {
                daftarPengajuan.set(i, pengajuan);
                return true;
            }
        }

        return false;
    }
}
