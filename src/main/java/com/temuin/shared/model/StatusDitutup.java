package com.temuin.shared.model;

public class StatusDitutup extends StatusTim{
    @Override
    public boolean bolehMenerimaAnggota() {
        return false;
    }

    @Override
    public String getNamaStatus() {
        return "closed";
    }
}
