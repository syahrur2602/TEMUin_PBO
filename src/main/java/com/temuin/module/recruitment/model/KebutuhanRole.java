package com.temuin.module.recruitment.model;

public class KebutuhanRole {
    private int idRole;
    private String namaRole;
    private int kuotaTersedia;

    public KebutuhanRole() {
    }

    public KebutuhanRole(int idRole, String namaRole, int kuotaTersedia) {
        setIdRole(idRole);
        setNamaRole(namaRole);
        setKuotaTersedia(kuotaTersedia);
    }

    public int getIdRole() {
        return idRole;
    }

    public void setIdRole(int idRole) {
        this.idRole = idRole;
    }

    public String getNamaRole() {
        return namaRole;
    }

    public void setNamaRole(String namaRole) {
        if (namaRole == null || namaRole.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama role tidak boleh kosong.");
        }
        this.namaRole = namaRole.trim();
    }

    public int getKuotaTersedia() {
        return kuotaTersedia;
    }

    public void setKuotaTersedia(int kuotaTersedia) {
        if (kuotaTersedia < 0) {
            throw new IllegalArgumentException("Kuota tersedia tidak boleh negatif.");
        }
        this.kuotaTersedia = kuotaTersedia;
    }

    @Override
    public String toString() {
        return namaRole + " (Sisa slot: " + kuotaTersedia + ")";
    }
}
