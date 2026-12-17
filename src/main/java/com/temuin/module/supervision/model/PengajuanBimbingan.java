
package com.temuin.module.supervision.model;

import java.time.LocalDateTime;

public class PengajuanBimbingan {

    private final int id;
    private final int timId;
    private final int dosenId;
    private final String proposal;

    private StatusPengajuan status;

    private final LocalDateTime createdAt;

    // Constructor untuk pengajuan baru
    public PengajuanBimbingan(
            int timId,
            int dosenId,
            String proposal) {

        this(0, timId, dosenId, proposal,
                StatusPengajuan.MENUNGGU, null);
    }

    // Constructor untuk data dari database
    public PengajuanBimbingan(
            int id,
            int timId,
            int dosenId,
            String proposal,
            StatusPengajuan status,
            LocalDateTime createdAt) {

        if (timId <= 0 || dosenId <= 0) {
            throw new IllegalArgumentException(
                "ID tim dan dosen harus valid."
            );
        }

        if (proposal == null || proposal.isBlank()) {
            throw new IllegalArgumentException(
                "Proposal wajib diisi."
            );
        }

        if (status == null) {
            throw new IllegalArgumentException(
                "Status pengajuan tidak boleh null."
            );
        }

        this.id = id;
        this.timId = timId;
        this.dosenId = dosenId;
        this.proposal = proposal;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getter
    public int getId() {
        return id;
    }

    public int getTimId() {
        return timId;
    }

    public int getDosenId() {
        return dosenId;
    }

    public String getProposal() {
        return proposal;
    }

    public StatusPengajuan getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Perilaku entity
    public void terima() {
        pastikanMasihMenunggu();
        this.status = StatusPengajuan.DITERIMA;
    }

    public void tolak() {
        pastikanMasihMenunggu();
        this.status = StatusPengajuan.DITOLAK;
    }

    public boolean isMenunggu() {
        return status == StatusPengajuan.MENUNGGU;
    }

    private void pastikanMasihMenunggu() {
        if (!isMenunggu()) {
            throw new IllegalStateException(
                "Pengajuan sudah diproses sebelumnya."
            );
        }
    }
}
