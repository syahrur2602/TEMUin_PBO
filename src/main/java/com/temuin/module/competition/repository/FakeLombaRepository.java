package com.temuin.module.competition.repository;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.service.LombaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Stub: data disimpan di ArrayList, dipakai untuk menguji service tanpa database
public class FakeLombaRepository implements LombaRepository {

    private List<InfoLomba> data = new ArrayList<>();
    private int nextId = 1;

    public FakeLombaRepository() {
        LocalDate hariIni = LocalDate.now();
        save(new InfoLomba(1, "Lomba Esai Ilmiah", "Esai tingkat nasional", "Esai",
                hariIni.minusDays(3), "esai.jpg", "https://contoh.id/esai"));
        save(new InfoLomba(1, "Business Plan Nasional", "Lomba rencana bisnis", "Business Plan",
                hariIni, "bisnis.jpg", "https://contoh.id/bisnis"));
        save(new InfoLomba(1, "Hackathon JTI", "Lomba coding 24 jam", "Hackathon, IT",
                hariIni.plusDays(10), "hackathon.jpg", "https://contoh.id/hackathon"));
    }

    @Override
    public List<InfoLomba> findAll() {
        return new ArrayList<>(data);
    }

    @Override
    public InfoLomba findById(int id) {
        for (InfoLomba lomba : data) {
            if (lomba.getId() == id) {
                return lomba;
            }
        }
        return null;
    }

    @Override
    public List<InfoLomba> searchByJudul(String keyword) {
        List<InfoLomba> hasil = new ArrayList<>();
        for (InfoLomba lomba : data) {
            if (lomba.getJudul().toLowerCase().contains(keyword.toLowerCase())) {
                hasil.add(lomba);
            }
        }
        return hasil;
    }

    @Override
    public InfoLomba save(InfoLomba lomba) {
        if (lomba.isBaru()) {
            InfoLomba baru = lomba.denganId(nextId);
            nextId++;
            data.add(baru);
            return baru;
        }
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == lomba.getId()) {
                data.set(i, lomba);
                return lomba;
            }
        }
        throw new LombaException("Lomba dengan ID " + lomba.getId() + " tidak ditemukan.");
    }

    @Override
    public void delete(int id) {
        InfoLomba lomba = findById(id);
        if (lomba == null) {
            throw new LombaException("Lomba dengan ID " + id + " tidak ditemukan.");
        }
        data.remove(lomba);
    }
}