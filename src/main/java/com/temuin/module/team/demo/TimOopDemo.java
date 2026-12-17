package com.temuin.module.team.demo;

import com.temuin.module.team.repository.InMemoryTimRepository;
import com.temuin.module.team.repository.TimRepository;
import com.temuin.module.team.service.TimService;
import com.temuin.module.team.model.StatusTim;
import com.temuin.module.team.model.StatusDibuka;
import com.temuin.module.team.model.StatusDitutup;
import com.temuin.shared.model.TimLomba;

import java.time.LocalDate;

public class TimOopDemo {

    public static void main(String[] args) throws Exception {

        // Interface memiliki dua implementor:
        // InMemoryTimRepository dan JdbcTimRepository.
        // Demo memakai InMemory agar tidak membutuhkan koneksi database.
        TimRepository repository = new InMemoryTimRepository();

        // Dependency Injection melalui constructor.
        TimService service = new TimService(repository);

        TimLomba tim = new TimLomba();
        tim.setKetuaId(1);
        tim.setNamaTim("ByteForce");
        tim.setNamaLomba("Hackathon Kampus");
        tim.setJumlahAnggota(3);
        tim.setTanggalPenutupan(LocalDate.now().plusDays(14));

        int id = service.buatTim(tim);
        System.out.println("Tim berhasil dibuat dan dipublikasikan. ID: " + id);

        // Polymorphism: satu tipe parent dapat menunjuk dua subclass.
        StatusTim status = new StatusDibuka();
        System.out.println("Status " + status.getNamaStatus()
                + " bisa menerima anggota: " + status.bolehMenerimaAnggota());

        status = new StatusDitutup();
        System.out.println("Status " + status.getNamaStatus()
                + " bisa menerima anggota: " + status.bolehMenerimaAnggota());

        // Pemanggilan perilaku tidak membutuhkan if/switch berdasarkan subclass.
        System.out.println("Tim bisa menerima anggota: "
                + tim.getAturanStatus().bolehMenerimaAnggota());
    }
}
