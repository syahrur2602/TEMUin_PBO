package com.temuin.shared.model;

public class StatusDiblokir extends StatusTim{
     @Override
    public boolean bolehMenerimaAnggota() {
        return false;
    }

    @Override
    public String getNamaStatus() {
        return "banned";
    }
}
