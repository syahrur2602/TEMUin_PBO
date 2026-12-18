package com.temuin.module.recruitment.demo;

import com.temuin.module.recruitment.model.LamaranAnggota;
import com.temuin.module.recruitment.model.StatusLamaran;
import com.temuin.shared.model.KebutuhanRole;
import com.temuin.shared.model.TimLomba;

public class RectruitmentDemo {
    public static void main(String[] args) {
        System.out.println("=== DEMO OOP MODUL RECRUITMENT TEMUin ===\n");

        // 1. Membuat objek TimLomba (shared.model)
        TimLomba tim = new TimLomba();
        tim.setId(1);
        tim.setNamaTim("TIM TAM");
        tim.setNamaLomba("HACKATHON IPFEST 2027");
        tim.setNamaKetua("Zahra");
        tim.setJumlahAnggota(2);
        tim.setStatusTim("open");

        // 2. Menambahkan KebutuhanRole (Komposisi)
        KebutuhanRole roleFrontend = new KebutuhanRole("Frontend", "UI & Responsive Web", 1, 0);
        roleFrontend.setId(1);
        KebutuhanRole roleBackend = new KebutuhanRole("Backend", "API & Database", 1, 0);
        roleBackend.setId(2);
        tim.tambahKebutuhanRole(roleFrontend);
        tim.tambahKebutuhanRole(roleBackend);

        System.out.println("Tim dibuat       : " + tim);
        System.out.println("Daftar Role      : " + tim.getDaftarRole());
        System.out.println("Masih Open?      : " + tim.isOpen());

        // 3. Membuat objek LamaranAnggota (Enkapsulasi & Enum)
        LamaranAnggota lamaran1 = new LamaranAnggota(
                tim.getId(),
                102,
                roleFrontend.getNamaRole(),
                "Saya berpengalaman React dan Tailwind CSS.");
        lamaran1.setNamaKandidat("Budi");

        System.out.println("\n--- Pengajuan Lamaran Masuk ---");
        System.out.println("Pelamar          : " + lamaran1.getNamaKandidat());
        System.out.println("Role Dilamar     : " + lamaran1.getPosisiDilamar());
        System.out.println("Status Awal      : " + lamaran1.getStatus());

        // 4. Simulasi Ketua Tim Menerima Lamaran
        lamaran1.setStatus(StatusLamaran.DITERIMA);
        roleFrontend.getTerisi();
        tim.setJumlahDiterima(tim.getJumlahDiterima() + 1);

        // 5. Uji Validasi Enkapsulasi (kuota tidak boleh negatif)
        try {
            roleFrontend.setKuota(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("\n[Validasi Berhasil] " + e.getMessage());
        }

        // 6. Simulasi auto-close jika kuota penuh
        LamaranAnggota lamaran2 = new LamaranAnggota(
                tim.getId(),
                103,
                roleBackend.getNamaRole(),
                "Siap pegang API & PostgreSQL.");
        lamaran2.setStatus(StatusLamaran.DITERIMA);
        roleBackend.getTerisi();
        tim.setJumlahDiterima(tim.getJumlahDiterima() + 1);

        if (tim.getJumlahDiterima() >= tim.getJumlahAnggota()) {
            tim.setStatusTim("closed");
        }

        System.out.println("\n--- Hasil Akhir Seleksi ---");
        System.out.println("Kuota Terisi     : " + tim.getJumlahDiterima() + "/" + tim.getJumlahAnggota());
        System.out.println("Status Tim       : " + tim.getStatusTim().toUpperCase());
        System.out.println("Sisa Slot Role   : " + tim.getDaftarRole());

    }
}
