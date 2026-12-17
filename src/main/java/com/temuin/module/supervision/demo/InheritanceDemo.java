
package com.temuin.module.supervision.demo;

import com.temuin.module.supervision.model.NotifikasiBimbingan;
import com.temuin.module.supervision.model.NotifikasiDiterima;
import com.temuin.module.supervision.model.NotifikasiDitolak;

public class InheritanceDemo {

    public static void main(String[] args) {

        NotifikasiBimbingan notifikasi;

        notifikasi = new NotifikasiDiterima(8);
        System.out.println(notifikasi.buatPesan());

        notifikasi = new NotifikasiDitolak(9);
        System.out.println(notifikasi.buatPesan());
    }
}
