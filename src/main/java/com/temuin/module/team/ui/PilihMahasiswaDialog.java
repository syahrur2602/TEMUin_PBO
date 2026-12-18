
package com.temuin.module.team.ui;

import com.temuin.module.team.model.MahasiswaOption;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PilihMahasiswaDialog {

    public static MahasiswaOption tampilkan(
            Component parent,
            List<MahasiswaOption> daftarMahasiswa) {

        if (daftarMahasiswa == null || daftarMahasiswa.isEmpty()) {
            JOptionPane.showMessageDialog(
                parent,
                "Belum ada mahasiswa yang tersedia.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }

        JComboBox<MahasiswaOption> comboMahasiswa =
                new JComboBox<>(
                    daftarMahasiswa.toArray(new MahasiswaOption[0])
                );

        int hasil = JOptionPane.showConfirmDialog(
            parent,
            comboMahasiswa,
            "Pilih Ketua Tim",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (hasil == JOptionPane.OK_OPTION) {
            return (MahasiswaOption) comboMahasiswa.getSelectedItem();
        }

        return null;
    }
}
