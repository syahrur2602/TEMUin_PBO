package com.temuin.module.competition;

import com.temuin.module.competition.model.StatusDibuka;
import com.temuin.module.competition.model.StatusDitutup;
import com.temuin.module.competition.model.StatusPendaftaran;
import com.temuin.module.competition.model.StatusSegeraDitutup;
import com.temuin.module.competition.repository.JdbcLombaRepository;
import com.temuin.module.competition.service.LombaService;
import com.temuin.module.competition.ui.LombaFrame;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

// Titik perakitan modul: satu-satunya tempat objek konkret dibuat
public class CompetitionModule {

    // Urutan penting: status yang lebih spesifik diletakkan lebih dulu
    public static List<StatusPendaftaran> daftarStatus() {
        List<StatusPendaftaran> daftar = new ArrayList<>();
        daftar.add(new StatusSegeraDitutup());
        daftar.add(new StatusDibuka());
        daftar.add(new StatusDitutup());
        return daftar;
    }

    public static LombaService buatService() {
        return new LombaService(new JdbcLombaRepository(), daftarStatus());
    }

    // Dipanggil dari MainFrame saat tombol "Informasi Lomba" diklik
    public static void buka(Component parent) {
        try {
            LombaFrame frame = new LombaFrame(buatService());
            frame.setLocationRelativeTo(parent);
            frame.setVisible(true);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                    "Modul Informasi Lomba gagal dibuka:\n" + e.getMessage());
        }
    }
}