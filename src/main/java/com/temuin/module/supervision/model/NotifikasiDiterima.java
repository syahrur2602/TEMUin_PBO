
package com.temuin.module.supervision.model;

public class NotifikasiDiterima extends NotifikasiBimbingan {

    public NotifikasiDiterima(int pengajuanId) {
        super(pengajuanId);
    }

    @Override
    public String buatPesan() {
        return "Pengajuan #" + getPengajuanId()
                + " berhasil diterima sebagai bimbingan.";
    }
}
