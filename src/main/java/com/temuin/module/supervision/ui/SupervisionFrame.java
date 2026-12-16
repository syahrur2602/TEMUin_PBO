
package com.temuin.module.supervision.ui;

import javax.swing.*;
import java.awt.*;

import com.temuin.module.supervision.repository.JdbcPengajuanRepository;
import com.temuin.module.supervision.service.PengajuanService;

public class SupervisionFrame extends JFrame {

    public SupervisionFrame() {

        setTitle("TEMUin - Pengajuan Bimbingan");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JdbcPengajuanRepository repository =
                new JdbcPengajuanRepository();

        PengajuanService service =
                new PengajuanService(repository);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab(
            "Mahasiswa",
            new FormPengajuanPanel(service)
        );

        tabbedPane.addTab(
            "Dosen",
            new DaftarPengajuanPanel(service)
        );

        add(tabbedPane, BorderLayout.CENTER);
    }
}
