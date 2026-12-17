
package com.temuin.module.supervision.model;

public abstract class NotifikasiBimbingan {

    private final int pengajuanId;

    public NotifikasiBimbingan(int pengajuanId) {
        this.pengajuanId = pengajuanId;
    }

    public int getPengajuanId() {
        return pengajuanId;
    }

    public abstract String buatPesan();
}
