package com.temuin.module.team.service;

import com.temuin.module.team.repository.TimRepository;
import com.temuin.module.team.model.StatusDibuka;
import com.temuin.module.team.model.StatusDitutup;
import com.temuin.shared.model.TimLomba;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TimService {
    private TimRepository timRepository;

    // Constructor injection: service bergantung pada interface.
    public TimService(TimRepository timRepository) {
        this.timRepository = timRepository;
    }

    /**
     * Membuat sekaligus mempublikasikan tim.
     * Tim langsung berstatus open setelah disimpan.
     */
    public int buatTim(TimLomba tim) throws TimException {
        validasiData(tim);

        try {
            // Cek apakah ketua masih memiliki tim yang berstatus open.
            if (timRepository.punyaTimAktif(tim.getKetuaId())) {
                throw new TimException(
                        "Kamu masih memiliki tim yang pendaftarannya dibuka. "
                                + "Tutup pendaftaran tim sebelumnya sebelum membuat tim baru.");
            }

            tim.setJumlahDiterima(0);
            tim.setAturanStatus(new StatusDibuka());
            tim.setSudahDitinjau(false);

            return timRepository.save(tim);

        } catch (SQLException e) {
            throw new TimException("Gagal membuat tim.", e);
        }
    }

    public TimLomba cariTim(int timId) throws TimException {
        try {
            return timRepository.findById(timId);
        } catch (SQLException e) {
            throw new TimException("Gagal mengambil data tim.", e);
        }
    }

    public boolean punyaTimAktif(int ketuaId) throws TimException {
        try {
            return timRepository.punyaTimAktif(ketuaId);
        } catch (SQLException e) {
            throw new TimException("Gagal memeriksa status tim.", e);
        }
    }

    public List<TimLomba> daftarTimKetua(int ketuaId) throws TimException {
        try {
            return timRepository.findByKetua(ketuaId);
        } catch (SQLException e) {
            throw new TimException("Gagal mengambil daftar tim.", e);
        }
    }

    public void editTim(TimLomba tim) throws TimException {
        validasiData(tim);

        try {
            int jumlahDiterima = timRepository.countAnggotaDiterima(tim.getId());

            if (tim.getJumlahAnggota() < jumlahDiterima) {
                throw new TimException(
                        "Kuota tidak boleh lebih kecil dari jumlah anggota yang diterima.");
            }

            tim.setJumlahDiterima(jumlahDiterima);

            // Jika kuota sudah terpenuhi, tim tetap tertutup.
            // Jika sebelumnya ditutup karena kuota penuh dan kuota dinaikkan,
            // tim dapat dibuka kembali.
            if (jumlahDiterima >= tim.getJumlahAnggota()) {
                tim.setAturanStatus(new StatusDitutup());
            } else if (tim.getAturanStatus().getNamaStatus().equals("closed")) {
                tim.setAturanStatus(new StatusDibuka());
            }

            timRepository.update(tim);
        } catch (SQLException e) {
            throw new TimException("Gagal mengubah data tim.", e);
        }
    }

    public void tutupTim(int timId, int ketuaId) throws TimException {
        try {
            TimLomba tim = timRepository.findById(timId);

            if (tim == null) {
                throw new TimException("Tim tidak ditemukan.");
            }
            if (tim.getKetuaId() != ketuaId) {
                throw new TimException("Kamu bukan ketua dari tim ini.");
            }

            timRepository.close(timId);
        } catch (SQLException e) {
            throw new TimException("Gagal menutup pendaftaran tim.", e);
        }
    }

    private void validasiData(TimLomba tim) throws TimException {
        if (tim == null) {
            throw new TimException("Data tim belum diisi.");
        }
        if (tim.getKetuaId() <= 0) {
            throw new TimException("Ketua tim tidak valid.");
        }
        if (kosong(tim.getNamaTim())) {
            throw new TimException("Nama tim wajib diisi.");
        }
        if (kosong(tim.getNamaLomba())) {
            throw new TimException("Nama kompetisi wajib diisi.");
        }
        if (tim.getJumlahAnggota() < 1) {
            throw new TimException("Jumlah anggota minimal 1.");
        }
        if (tim.getTanggalPenutupan() == null) {
            throw new TimException("Tanggal penutupan wajib diisi.");
        }
        if (tim.getTanggalPenutupan().isBefore(LocalDate.now())) {
            throw new TimException("Tanggal penutupan tidak boleh di masa lalu.");
        }
        validasiGambar(tim.getGambar());
    }

    private boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    private void validasiGambar(String gambar) throws TimException {
        if (kosong(gambar)) {
            return;
        }

        String nama = gambar.toLowerCase();
        if (!nama.endsWith(".jpg") && !nama.endsWith(".jpeg")
                && !nama.endsWith(".png") && !nama.endsWith(".webp")) {
            throw new TimException("Format gambar harus JPG, JPEG, PNG, atau WEBP.");
        }
    }
}
