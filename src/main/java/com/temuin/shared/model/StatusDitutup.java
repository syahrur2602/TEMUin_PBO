package com.temuin.shared.model;

public class StatusDitutup extends StatusTim {

    @Override
    public boolean bolehMenerimaAnggota() {
        return false;
    }

    @Override
    public boolean bolehDibukaKembali() {
        return true;
    }

    @Override
    public String getNamaStatus() {
        return "closed";
    }

    @Override
    public String getLabelStatus() {
        return "Ditutup";
    }
}
