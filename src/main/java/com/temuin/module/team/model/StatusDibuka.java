package com.temuin.module.team.model;

public class StatusDibuka extends StatusTim{
    @Override
    public boolean bolehMenerimaAnggota() {
        return true;
    }

    @Override
    public String getNamaStatus() {
        return "open";
    }
}
