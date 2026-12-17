package com.temuin.module.competition.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class InfoLomba {

    private final int id;
    private final Integer adminId;
    private String judul;
    private String deskripsi;
    private String kategori;
    private LocalDate tanggalPenutupan;
    private String poster;
    private String linkDetail;

    public InfoLomba(Integer adminId, String judul, String deskripsi, String kategori,
                     LocalDate tanggalPenutupan, String poster, String linkDetail) {
        this(0, adminId, judul, deskripsi, kategori, tanggalPenutupan, poster, linkDetail);
    }

    public InfoLomba(int id, Integer adminId, String judul, String deskripsi, String kategori,
                     LocalDate tanggalPenutupan, String poster, String linkDetail) {
        this.id = id;
        this.adminId = adminId;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
        this.tanggalPenutupan = tanggalPenutupan;
        this.poster = poster;
        this.linkDetail = linkDetail;
    }

    public InfoLomba denganId(int idBaru) {
        return new InfoLomba(idBaru, adminId, judul, deskripsi, kategori,
                tanggalPenutupan, poster, linkDetail);
    }

    public int getId() { return id; }
    public Integer getAdminId() { return adminId; }
    public String getJudul() { return judul; }
    public String getDeskripsi() { return deskripsi; }
    public String getKategori() { return kategori; }
    public LocalDate getTanggalPenutupan() { return tanggalPenutupan; }
    public String getPoster() { return poster; }
    public String getLinkDetail() { return linkDetail; }

    public void setJudul(String judul) { this.judul = judul; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public void setTanggalPenutupan(LocalDate tanggalPenutupan) { this.tanggalPenutupan = tanggalPenutupan; }
    public void setPoster(String poster) { this.poster = poster; }
    public void setLinkDetail(String linkDetail) { this.linkDetail = linkDetail; }

    public boolean isBaru() {
        return id == 0;
    }

    public long getSisaHari(LocalDate hariIni) {
        return ChronoUnit.DAYS.between(hariIni, tanggalPenutupan);
    }

    public List<String> getDaftarKategori() {
        List<String> hasil = new ArrayList<>();
        if (kategori == null) {
            return hasil;
        }
        for (String k : kategori.split(",")) {
            if (!k.isBlank()) {
                hasil.add(k.trim());
            }
        }
        return hasil;
    }

    @Override
    public String toString() {
        return judul;
    }
}