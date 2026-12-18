package com.temuin.shared.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.temuin.module.team.model.StatusDiblokir;
import com.temuin.module.team.model.StatusDibuka;
import com.temuin.module.team.model.StatusDitutup;
import com.temuin.module.team.model.StatusTim;

public class TimLomba {
     private int id;
    private int ketuaId;
    private String namaKetua;
    private int lombaId;
    private String gambar;
    private String namaTim;
    private String namaLomba;
    private String kategori;
    private String deskripsi;
    private String skillsDibutuhkan;
    private int jumlahAnggota;
    private int jumlahDiterima;
    private LocalDate tanggalPenutupan;
    private StatusTim status;
    private boolean sudahDitinjau;
    private List<KebutuhanRole> daftarRole;

    public TimLomba() {
        daftarRole = new ArrayList<>();
        status = new StatusDibuka();
    }

    public boolean isOpen() {
        return status.bolehMenerimaAnggota()
                && jumlahDiterima < jumlahAnggota;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getKetuaId() { return ketuaId; }
    public void setKetuaId(int ketuaId) { this.ketuaId = ketuaId; }

    public String getNamaKetua() { return namaKetua; }
    public void setNamaKetua(String namaKetua) { this.namaKetua = namaKetua; }

    public int getLombaId() { return lombaId; }
    public void setLombaId(int lombaId) { this.lombaId = lombaId; }

    public String getGambar() { return gambar; }
    public void setGambar(String gambar) { this.gambar = gambar; }

    public String getNamaTim() { return namaTim; }
    public void setNamaTim(String namaTim) { this.namaTim = namaTim; }

    public String getNamaLomba() { return namaLomba; }
    public void setNamaLomba(String namaLomba) { this.namaLomba = namaLomba; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getSkillsDibutuhkan() { return skillsDibutuhkan; }
    public void setSkillsDibutuhkan(String skillsDibutuhkan) {
        this.skillsDibutuhkan = skillsDibutuhkan;
    }

    public int getJumlahAnggota() { return jumlahAnggota; }
    public void setJumlahAnggota(int jumlahAnggota) {
        if (jumlahAnggota < 1) {
            throw new IllegalArgumentException("Jumlah anggota minimal 1.");
        }
        this.jumlahAnggota = jumlahAnggota;
    }

    public int getJumlahDiterima() { return jumlahDiterima; }
    public void setJumlahDiterima(int jumlahDiterima) {
        if (jumlahDiterima < 0) {
            throw new IllegalArgumentException("Jumlah diterima tidak boleh negatif.");
        }
        this.jumlahDiterima = jumlahDiterima;
    }



    public LocalDate getTanggalPenutupan() { return tanggalPenutupan; }
    public void setTanggalPenutupan(LocalDate tanggalPenutupan) {
        this.tanggalPenutupan = tanggalPenutupan;
    }

    public String getStatusTim() { return status.getNamaStatus(); }

    public void setStatusTim(String statusTim) {
        if (statusTim == null) {
            status = new StatusDitutup();
        } else if (statusTim.equalsIgnoreCase("open")) {
            status = new StatusDibuka();
        } else if (statusTim.equalsIgnoreCase("banned")) {
            status = new StatusDiblokir();
        } else {
            status = new StatusDitutup();
        }
    }

    public StatusTim getAturanStatus() { return status; }

    public void setAturanStatus(StatusTim status) {
        if (status == null) {
            throw new IllegalArgumentException("Status tim tidak boleh null.");
        }
        this.status = status;
    }

    public boolean isSudahDitinjau() { return sudahDitinjau; }
    public void setSudahDitinjau(boolean sudahDitinjau) {
        this.sudahDitinjau = sudahDitinjau;
    }

    public List<KebutuhanRole> getDaftarRole() { return daftarRole; }
    public void setDaftarRole(List<KebutuhanRole> daftarRole) {
        if (daftarRole == null) {
            this.daftarRole = new ArrayList<>();
        } else {
            this.daftarRole = daftarRole;
        }
    }

    public void tambahKebutuhanRole(KebutuhanRole role) {
        if (role != null) {
            this.daftarRole.add(role);
        }
    }

    @Override
    public String toString(){
        return namaTim + " - " + namaLomba + " [" + namaKetua + "]";
    }
}
