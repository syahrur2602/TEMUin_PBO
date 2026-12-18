package com.temuin.shared.model;

public class StatusDiblokir extends StatusTim {

    @Override
    public boolean bolehMenerimaAnggota() {
        return false;
    }

    @Override
    public boolean bolehDibukaKembali() {
        return false;
    }

    @Override
    public String getNamaStatus() {
        return "banned";
    }

    @Override
    public String getLabelStatus() {
        return "Diblokir";
    }
}
