package com.temuin.module.competition.demo;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.model.StatusDibuka;
import com.temuin.module.competition.model.StatusDitutup;
import com.temuin.module.competition.model.StatusPendaftaran;
import com.temuin.module.competition.model.StatusSegeraDitutup;
import com.temuin.module.competition.repository.FakeLombaRepository;
import com.temuin.module.competition.repository.LombaRepository;
import com.temuin.module.competition.service.LombaService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Demo OCP: LombaService yang sama, sebelum dan sesudah StatusSegeraDitutup ditambahkan
public class MainOcpLomba {

    public static void main(String[] args) {
        LombaRepository repo = new FakeLombaRepository();
        repo.save(new InfoLomba(1, "Lomba Desain Poster", "Desain poster digital", "Desain",
                LocalDate.now().plusDays(2), "poster.png", "https://contoh.id/poster"));

        List<StatusPendaftaran> statusLama = new ArrayList<>();
        statusLama.add(new StatusDibuka());
        statusLama.add(new StatusDitutup());

        List<StatusPendaftaran> statusBaru = new ArrayList<>();
        statusBaru.add(new StatusSegeraDitutup()); // jenis baru, diletakkan paling depan
        statusBaru.add(new StatusDibuka());
        statusBaru.add(new StatusDitutup());

        System.out.println("Sebelum (2 jenis status):");
        tampilkan(new LombaService(repo, statusLama));

        System.out.println("\nSesudah (StatusSegeraDitutup ditambahkan):");
        tampilkan(new LombaService(repo, statusBaru));
    }

    private static void tampilkan(LombaService service) {
        for (InfoLomba l : service.semua()) {
            System.out.println("   " + l.getJudul() + " | " + service.labelStatus(l));
        }
    }
}