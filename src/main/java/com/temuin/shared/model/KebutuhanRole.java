package com.temuin.shared.model;

public class KebutuhanRole {
    private int id;
    private String namaRole;
    private String deskripsiRole;
    private int kuota;
    private int terisi;

    public KebutuhanRole() {
    }

    public KebutuhanRole(String namaRole, String deskripsiRole,
                         int kuota, int terisi) {
        this.namaRole = namaRole;
        this.deskripsiRole = deskripsiRole;
        setKuota(kuota);
        setTerisi(terisi);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaRole() {
        return namaRole;
    }

    public void setNamaRole(String namaRole) {
        this.namaRole = namaRole;
    }

    public String getDeskripsiRole() {
        return deskripsiRole;
    }

    public void setDeskripsiRole(String deskripsiRole) {
        this.deskripsiRole = deskripsiRole;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        if (kuota < 0) {
            throw new IllegalArgumentException("Kuota role tidak boleh negatif.");
        }
        this.kuota = kuota;
    }

    public int getTerisi() {
        return terisi;
    }

    public void setTerisi(int terisi) {
        if (terisi < 0) {
            throw new IllegalArgumentException("Jumlah terisi tidak boleh negatif.");
        }
        this.terisi = terisi;
    }

    public int getKuotaTersedia() {
        return Math.max(0, this.kuota - this.terisi);
    }

    @Override
    public String toString() {
        return namaRole + " (Sisa slot: " + getKuotaTersedia() + ")";
    }
}
