package com.temuin.shared.model;

public class StatusDibuka extends StatusTim {

    @Override
    public boolean bolehMenerimaAnggota() {
        return true;
    }

    @Override
    public boolean bolehDibukaKembali() {
        return false;
    }

    @Override
    public String getNamaStatus() {
        return "open";
    }

    @Override
    public String getLabelStatus() {
        return "Dibuka";
    }
}
