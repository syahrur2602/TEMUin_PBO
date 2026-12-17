package com.temuin.module.competition.service;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.model.StatusPendaftaran;
import com.temuin.module.competition.repository.LombaRepository;
import java.time.LocalDate;
import java.util.List;

// Logika bisnis modul informasi lomba: validasi dan penentuan status.
// Tidak berisi SQL dan tidak mengenal tampilan.
public class LombaService {

    private LombaRepository repository;
    private List<StatusPendaftaran> daftarStatus;

    // DIP: repository (interface) dan daftar status (abstract class) diberikan dari luar
    public LombaService(LombaRepository repository, List<StatusPendaftaran> daftarStatus) {
        this.repository = repository;
        this.daftarStatus = daftarStatus;
    }

    public List<InfoLomba> semua() {
        return repository.findAll();
    }

    public List<InfoLomba> cari(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return repository.findAll();
        }
        return repository.searchByJudul(keyword.trim());
    }

    public InfoLomba ambil(int id) {
        InfoLomba lomba = repository.findById(id);
        if (lomba == null) {
            throw new LombaException("Lomba dengan ID " + id + " tidak ditemukan.");
        }
        return lomba;
    }

    // Validasi sama dengan proses-buat-lomba.php, lalu simpan
    public InfoLomba simpan(InfoLomba lomba) {
        wajibDiisi(lomba.getJudul(), "Judul");
        wajibDiisi(lomba.getDeskripsi(), "Deskripsi");
        wajibDiisi(lomba.getKategori(), "Kategori");
        wajibDiisi(lomba.getPoster(), "Poster");
        wajibDiisi(lomba.getLinkDetail(), "Link detail");
        if (lomba.getTanggalPenutupan() == null) {
            throw new LombaException("Tanggal penutupan wajib diisi.");
        }
        if (!posterValid(lomba.getPoster())) {
            throw new LombaException("Format poster tidak didukung. Gunakan JPG, JPEG, PNG, atau WEBP.");
        }
        return repository.save(lomba);
    }

    public void hapus(int id) {
        ambil(id); // memastikan datanya ada
        repository.delete(id);
    }

    // Polimorfisme: status dipilih lewat tipe induk, tanpa if/switch terhadap jenisnya
    public StatusPendaftaran statusUntuk(InfoLomba lomba, LocalDate hariIni) {
        long sisaHari = lomba.getSisaHari(hariIni);
        for (StatusPendaftaran status : daftarStatus) {
            if (status.cocok(sisaHari)) {
                return status;
            }
        }
        throw new LombaException("Tidak ada status yang cocok untuk sisa " + sisaHari + " hari.");
    }

    public String labelStatus(InfoLomba lomba) {
        LocalDate hariIni = LocalDate.now();
        StatusPendaftaran status = statusUntuk(lomba, hariIni);
        return status.getLabel(lomba.getSisaHari(hariIni));
    }

    private void wajibDiisi(String nilai, String namaField) {
        if (nilai == null || nilai.isBlank()) {
            throw new LombaException(namaField + " wajib diisi.");
        }
    }

    private boolean posterValid(String namaFile) {
        String nama = namaFile.toLowerCase();
        return nama.endsWith(".jpg") || nama.endsWith(".jpeg")
                || nama.endsWith(".png") || nama.endsWith(".webp");
    }
}