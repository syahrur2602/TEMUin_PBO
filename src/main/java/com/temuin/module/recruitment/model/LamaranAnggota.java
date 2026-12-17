package com.temuin.module.recruitment.model;

import java.time.LocalDateTime;

public class LamaranAnggota {
    private int id;
    private int timId;
    private int kandidatId;
    private String namaKandidat;
    private String portofolioKandidat;
    private String posisiDilamar;
    private String pesanLamaran;
    private StatusLamaran status;
    private LocalDateTime createdAt;

    public LamaranAnggota() {
        this.status = StatusLamaran.PENDING;
    }

    public LamaranAnggota(int timId, int kandidatId, String posisiDilamar, String pesanLamaran) {
        this.timId = timId;
        this.kandidatId = kandidatId;
        setPosisiDilamar(posisiDilamar);
        setPesanLamaran(pesanLamaran);
        this.status = StatusLamaran.PENDING;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTimId() {
        return timId;
    }

    public void setTimId(int timId) {
        this.timId = timId;
    }

    public int getKandidatId() {
        return kandidatId;
    }
    public void setKandidatId(int kandidatId) {
        this.kandidatId = kandidatId;
    }

    public String getNamaKandidat() {
        return namaKandidat;
    }

    public void setNamaKandidat(String namaKandidat) {
        this.namaKandidat = namaKandidat;
    }

    public String getPortofolioKandidat() {
        return portofolioKandidat;
    }

    public void setPortofolioKandidat(String portofolioKandidat) {
        this.portofolioKandidat = portofolioKandidat;
    }

    public String getPosisiDilamar() {
        return posisiDilamar;
    }

    public void setPosisiDilamar(String posisiDilamar) {
        if (posisiDilamar == null || posisiDilamar.trim().isEmpty()) {
            throw new IllegalArgumentException("Posisi dilamar tidak boleh kosong.");
        }
        this.posisiDilamar = posisiDilamar.trim();
    }

    public String getPesanLamaran() {
        return pesanLamaran;
    }

    public void setPesanLamaran(String pesanLamaran) {
        if (pesanLamaran == null || pesanLamaran.trim().isEmpty()) {
            throw new IllegalArgumentException("Pesan lamaran tidak boleh kosong.");
        }
        this.pesanLamaran = pesanLamaran.trim();
    }

    public StatusLamaran getStatus() {
        return status;
    }

    public void setStatus(StatusLamaran status) {
        if (status == null) {
            throw new IllegalArgumentException("Status lamaran tidak boleh null.");
        }
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
