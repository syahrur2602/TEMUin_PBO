
package com.temuin.module.supervision.model;

public class NotifikasiDitolak extends NotifikasiBimbingan {

    public NotifikasiDitolak(int pengajuanId) {
        super(pengajuanId);
    }

    @Override
    public String buatPesan() {
        return "Pengajuan #" + getPengajuanId()
                + " telah ditolak oleh dosen.";
    }
}
