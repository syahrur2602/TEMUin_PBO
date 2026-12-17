
package com.temuin.module.supervision.demo;

import com.temuin.module.supervision.repository.PengajuanRepository;
import com.temuin.module.supervision.repository.InMemoryPengajuanRepository;
import com.temuin.module.supervision.service.PengajuanService;
import com.temuin.module.supervision.model.PengajuanBimbingan;

import java.util.ArrayList;

public class RepositoryDemo {

    public static void main(String[] args) {

        // Pilih implementasi repository
        PengajuanRepository repository =
                new InMemoryPengajuanRepository();

        // Dependency diberikan melalui constructor
        PengajuanService service =
                new PengajuanService(repository);

        // Membuat pengajuan
        PengajuanBimbingan pengajuan =
                service.ajukanBimbingan(
                        10,
                        5,
                        "Proposal lomba pemrograman"
                );

        System.out.println(
                "Pengajuan berhasil dibuat. ID: "
                + pengajuan.getId()
        );

        // Mengambil daftar pengajuan
        ArrayList<PengajuanBimbingan> daftar =
                service.lihatPengajuan(5);

        for (PengajuanBimbingan data : daftar) {
            System.out.println(
                    "Tim: " + data.getTimId()
                    + " | Status: " + data.getStatus()
            );
        }

        // Menerima pengajuan
        service.terimaPengajuan(pengajuan.getId(), 5);

        System.out.println(
                "Status setelah diterima: "
                + service.lihatPengajuan(5)
                        .get(0).getStatus()
        );
    }
}
