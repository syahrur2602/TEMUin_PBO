package com.temuin.module.competition.model;

public abstract class StatusPendaftaran {

    public abstract boolean cocok(long sisaHari);

    public abstract String getLabel(long sisaHari);
}