package com.temuin.module.competition.repository;

import com.temuin.module.competition.model.InfoLomba;
import java.util.List;

// Kontrak akses data lomba. Service hanya mengenal interface ini.
public interface LombaRepository {

    List<InfoLomba> findAll();

    // Mengembalikan null kalau lomba dengan id itu tidak ada
    InfoLomba findById(int id);

    List<InfoLomba> searchByJudul(String keyword);

    // id 0: tambah data baru. Selain itu: ubah data lama.
    // Mengembalikan lomba yang tersimpan (sudah punya id dari database).
    InfoLomba save(InfoLomba lomba);

    void delete(int id);
}