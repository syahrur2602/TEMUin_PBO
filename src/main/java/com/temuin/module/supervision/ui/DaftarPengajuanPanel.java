
package com.temuin.module.supervision.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import com.temuin.module.supervision.model.NotifikasiBimbingan;
import com.temuin.module.supervision.model.PengajuanBimbingan;
import com.temuin.module.supervision.service.PengajuanService;

public class DaftarPengajuanPanel extends JPanel {

    private JTable tabelPengajuan;
    private DefaultTableModel modelTabel;
    private PengajuanService service;
    private JTextField dosenIdField;

    public DaftarPengajuanPanel(PengajuanService service) {

        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Daftar Pengajuan Bimbingan");
        title.setFont(new Font("Arial", Font.BOLD, 20));

        dosenIdField = new JTextField(10);
        JButton muatButton = new JButton("Muat Data");

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("ID Dosen:"));
        filterPanel.add(dosenIdField);
        filterPanel.add(muatButton);

        String[] kolom = {
            "ID", "ID Tim", "Proposal", "Status"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPengajuan = new JTable(modelTabel);
        tabelPengajuan.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(tabelPengajuan);

        JButton terimaButton = new JButton("Terima");
        JButton tolakButton = new JButton("Tolak");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(terimaButton);
        buttonPanel.add(tolakButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        muatButton.addActionListener(e -> muatData());

        terimaButton.addActionListener(e -> ubahStatus(true));
        tolakButton.addActionListener(e -> ubahStatus(false));
    }

    private void muatData() {

        try {
            int dosenId = Integer.parseInt(dosenIdField.getText().trim());

            ArrayList<PengajuanBimbingan> daftar =
                    service.lihatPengajuan(dosenId);

            modelTabel.setRowCount(0);

            for (PengajuanBimbingan pengajuan : daftar) {

                modelTabel.addRow(new Object[]{
                    pengajuan.getId(),
                    pengajuan.getTimId(),
                    pengajuan.getProposal(),
                    pengajuan.getStatus().getDatabaseValue()
                });
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "ID Dosen harus berupa angka."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage()
            );
        }
    }

    
    private void ubahStatus(boolean diterima) {

        int selectedRow = tabelPengajuan.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih pengajuan terlebih dahulu."
            );
            return;
        }

        int pengajuanId = (int) modelTabel.getValueAt(selectedRow, 0);

        try {

            int dosenId = Integer.parseInt(
                dosenIdField.getText().trim()
            );

            NotifikasiBimbingan notifikasi;

            if (diterima) {
                notifikasi = service.terimaPengajuan(
                    pengajuanId, dosenId
                );
            } else {
                notifikasi = service.tolakPengajuan(
                    pengajuanId, dosenId
                );
            }

            JOptionPane.showMessageDialog(
                this,
                notifikasi.buatPesan()
            );

            muatData();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal memproses pengajuan: " + e.getMessage()
            );
        }
    }

}
