package com.temuin.module.team.model;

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
