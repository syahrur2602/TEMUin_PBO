package com.temuin.module.team.repository;
import com.temuin.shared.model.TimLomba;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InMemoryTimRepository implements TimRepository {
     private List<TimLomba> daftarTim = new ArrayList<>();
    private int idBerikutnya = 1;

    @Override
    public int save(TimLomba tim) {
        tim.setId(idBerikutnya);
        daftarTim.add(tim);
        idBerikutnya++;
        return tim.getId();
    }

    @Override
    public TimLomba findById(int id) {
        for (TimLomba tim : daftarTim) {
            if (tim.getId() == id) {
                return tim;
            }
        }
        return null;
    }

    @Override
    public List<TimLomba> findByKetua(int ketuaId) {
        List<TimLomba> hasil = new ArrayList<>();
        for (TimLomba tim : daftarTim) {
            if (tim.getKetuaId() == ketuaId) {
                hasil.add(tim);
            }
        }
        return hasil;
    }

    @Override
public void update(TimLomba tim) throws SQLException {
    TimLomba dataLama = findById(tim.getId());

    if (dataLama == null || dataLama.getKetuaId() != tim.getKetuaId()) {
        throw new SQLException("Tim tidak ditemukan atau bukan milik ketua ini.");
    }

    dataLama.setGambar(tim.getGambar());
    dataLama.setNamaLomba(tim.getNamaLomba());
    dataLama.setNamaTim(tim.getNamaTim());
    dataLama.setDeskripsi(tim.getDeskripsi());
    dataLama.setSkillsDibutuhkan(tim.getSkillsDibutuhkan());
    dataLama.setJumlahAnggota(tim.getJumlahAnggota());
    dataLama.setTanggalPenutupan(tim.getTanggalPenutupan());
    dataLama.setKategori(tim.getKategori());
    dataLama.setLombaId(tim.getLombaId());
    dataLama.setStatusTim(tim.getStatusTim());
}

    @Override
    public void close(int timId) throws SQLException {
        TimLomba tim = findById(timId);
        if (tim == null) {
            throw new SQLException("Tim tidak ditemukan.");
        }
        tim.setStatusTim("closed");
    }

    @Override
    public int countAnggotaDiterima(int timId) {
        TimLomba tim = findById(timId);
        return tim == null ? 0 : tim.getJumlahDiterima();
    }
    @Override
public boolean punyaTimAktif(int ketuaId) {
    for (TimLomba tim : daftarTim) {
        if (tim.getKetuaId() == ketuaId
                && "open".equalsIgnoreCase(tim.getStatusTim())) {
            return true;
        }
    }
    return false;
}
}
