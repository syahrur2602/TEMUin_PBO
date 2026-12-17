package com.temuin.module.competition.model;

public class StatusSegeraDitutup extends StatusPendaftaran {

    private static final int BATAS_HARI = 3;

    @Override
    public boolean cocok(long sisaHari) {
        return sisaHari > 0 && sisaHari <= BATAS_HARI;
    }

    @Override
    public String getLabel(long sisaHari) {
        return "Segera ditutup (" + sisaHari + " hari lagi)";
    }
}