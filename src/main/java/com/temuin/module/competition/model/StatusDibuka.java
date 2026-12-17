package com.temuin.module.competition.model;

public class StatusDibuka extends StatusPendaftaran {

    @Override
    public boolean cocok(long sisaHari) {
        return sisaHari > 0;
    }

    @Override
    public String getLabel(long sisaHari) {
        return "Dibuka (" + sisaHari + " hari lagi)";
    }
}