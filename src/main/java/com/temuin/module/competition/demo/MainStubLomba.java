package com.temuin.module.competition.demo;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.model.StatusDibuka;
import com.temuin.module.competition.model.StatusDitutup;
import com.temuin.module.competition.model.StatusPendaftaran;
import com.temuin.module.competition.repository.FakeLombaRepository;
import com.temuin.module.competition.service.LombaException;
import com.temuin.module.competition.service.LombaService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Menguji LombaService dengan stub: tanpa database dan tanpa GUI
public class MainStubLomba {

    public static void main(String[] args) {
        List<StatusPendaftaran> daftarStatus = new ArrayList<>();
        daftarStatus.add(new StatusDibuka());
        daftarStatus.add(new StatusDitutup());
        LombaService service = new LombaService(new FakeLombaRepository(), daftarStatus);

        System.out.println("1. Daftar lomba beserta status");
        tampilkan(service.semua(), service);

        System.out.println("\n2. Tambah lomba valid");
        InfoLomba baru = service.simpan(new InfoLomba(1, "UI/UX Competition", "Desain aplikasi mobile",
                "Desain, UI/UX", LocalDate.now().plusDays(5), "uiux.png", "https://contoh.id/uiux"));
        System.out.println("   Tersimpan dengan ID " + baru.getId());

        System.out.println("\n3. Tambah lomba tanpa judul");
        try {
            service.simpan(new InfoLomba(1, "  ", "Deskripsi", "IT",
                    LocalDate.now().plusDays(3), "a.jpg", "https://contoh.id"));
            System.out.println("   Berhasil");
        } catch (LombaException e) {
            System.out.println("   Ditolak: " + e.getMessage());
        }

        System.out.println("\n4. Tambah lomba dengan poster PDF");
        try {
            service.simpan(new InfoLomba(1, "Lomba Poster", "Deskripsi", "Desain",
                    LocalDate.now().plusDays(3), "poster.pdf", "https://contoh.id"));
            System.out.println("   Berhasil");
        } catch (LombaException e) {
            System.out.println("   Ditolak: " + e.getMessage());
        }

        System.out.println("\n5. Cari \"lomba\"");
        tampilkan(service.cari("lomba"), service);

        System.out.println("\n6. Hapus ID 99");
        try {
            service.hapus(99);
            System.out.println("   Berhasil");
        } catch (LombaException e) {
            System.out.println("   Ditolak: " + e.getMessage());
        }

        System.out.println("\n7. Hapus ID 1, lalu tampilkan lagi");
        service.hapus(1);
        tampilkan(service.semua(), service);
    }

    private static void tampilkan(List<InfoLomba> daftar, LombaService service) {
        for (InfoLomba l : daftar) {
            System.out.println("   " + l.getId() + " | " + l.getJudul() + " | "
                    + l.getTanggalPenutupan() + " | " + service.labelStatus(l));
        }
    }
}