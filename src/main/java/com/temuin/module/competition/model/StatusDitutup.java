package com.temuin.module.competition.model;

public class StatusDitutup extends StatusPendaftaran {

    @Override
    public boolean cocok(long sisaHari) {
        return sisaHari <= 0;
    }

    @Override
    public String getLabel(long sisaHari) {
        return sisaHari == 0 ? "Ditutup hari ini" : "Sudah ditutup";
    }
}