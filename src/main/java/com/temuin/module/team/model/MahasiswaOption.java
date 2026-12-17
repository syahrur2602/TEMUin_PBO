package com.temuin.module.team.model;

public class MahasiswaOption {
   private int id;
    private String nama;

    public MahasiswaOption(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }  
    @Override
    public String toString() {
        return id + " - " + nama;
    }
}
