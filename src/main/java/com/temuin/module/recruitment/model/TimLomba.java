package com.temuin.module.recruitment.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TimLomba {
    private int id;
    private int ketuaId;
    private String namaKetua;
    private String namaTim;
    private String namaLomba;
    private String kategori;
    private String deskripsi;
    private String skillsDibutuhkan;
    private int jumlahAnggota;
    private int jumlahDiterima;
    private LocalDate tanggalPenutupan;
    private String statusTim;
    private boolean sudahDitinjau;
    private List<KebutuhanRole> daftarRole;

    public TimLomba() {
        this.daftarRole = new ArrayList<>();
        this.statusTim = "open";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKetuaId() {
        return ketuaId;
    }

    public void setKetuaId(int ketuaId) {
        this.ketuaId = ketuaId;
    }

    public String getNamaKetua() {
        return namaKetua;
    }

    public void setNamaKetua(String namaKetua) {
        this.namaKetua = namaKetua;
    }

    public String getNamaTim() {
        return namaTim;
    }

    public void setNamaTim(String namaTim) {
        this.namaTim = namaTim;
    }

    public String getNamaLomba() {
        return namaLomba;
    }

    public void setNamaLomba(String namaLomba) {
        this.namaLomba = namaLomba;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getSkillsDibutuhkan() {
        return skillsDibutuhkan;
    }

    public void setSkillsDibutuhkan(String skillsDibutuhkan) {
        this.skillsDibutuhkan = skillsDibutuhkan;
    }

    public int getJumlahAnggota() {
        return jumlahAnggota;
    }

    public void setJumlahAnggota(int jumlahAnggota) {
        if (jumlahAnggota < 1) {
            throw new IllegalArgumentException("Jumlah anggota minimal 1");
        }
        this.jumlahAnggota = jumlahAnggota;
    }

    public int getJumlahDiterima() {
        return jumlahDiterima;
    }

    public void setJumlahDiterima(int jumlahDiterima) {
        this.jumlahDiterima = Math.max(0, jumlahDiterima);
    }

    public LocalDate getTanggalPenutupan() {
        return tanggalPenutupan;
    }

    public void setTanggalPenutupan(LocalDate tanggalPenutupan) {
        this.tanggalPenutupan = tanggalPenutupan;
    }

    public String getStatusTim() {
        return statusTim;
    }

    public void setStatusTim(String statusTim) {
        if (statusTim != null && (statusTim.equalsIgnoreCase("open")
            || statusTim.equalsIgnoreCase("closed")
            || statusTim.equalsIgnoreCase("banned"))){
                this.statusTim = statusTim.toLowerCase();
            } else {
                this.statusTim = "open"; // Default value if invalid
            }   
    }

    public boolean isSudahDitinjau() {
        return sudahDitinjau;
    }

    public void setSudahDitinjau(boolean sudahDitinjau) {
        this.sudahDitinjau = sudahDitinjau;
    }

    public List<KebutuhanRole> getDaftarRole() {
        return daftarRole;
    }

    public void setDaftarRole(List<KebutuhanRole> daftarRole) {
        this.daftarRole = (daftarRole != null) ? daftarRole : new ArrayList<>();
    }

    public void tambahKebutuhanRole(KebutuhanRole role) {
        if (role != null) {
            this.daftarRole.add(role);
        }
    }

    public boolean isOpen(){
        return "open".equalsIgnoreCase(this.statusTim) && (this.jumlahDiterima < this.jumlahAnggota);
    }

    @Override
public String toString() {
    return namaTim + " - " + namaLomba + " [" + statusTim.toUpperCase() + "]";
}
}
