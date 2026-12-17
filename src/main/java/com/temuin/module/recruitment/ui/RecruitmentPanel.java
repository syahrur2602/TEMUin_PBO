package com.temuin.module.recruitment.ui;

import com.temuin.module.recruitment.model.KebutuhanRole;
import com.temuin.module.recruitment.model.LamaranAnggota;
import com.temuin.module.recruitment.model.StatusLamaran;
import com.temuin.module.recruitment.model.TimLomba;
import com.temuin.module.recruitment.repository.RecruitmentRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RecruitmentPanel extends JPanel{
    private final RecruitmentRepository repository = new RecruitmentRepository();
    private List<LamaranAnggota> currentLamaranList = new ArrayList<>();

    // Tab 1: Form Pengajuan Lamaran
    private JComboBox<TimLomba> cbTimApply;
    private JComboBox<KebutuhanRole> cbRoleTersedia;
    private JTextField txtKandidatId;
    private JTextArea txtPesan;
    private JLabel lblInfoTim;
    private JButton btnKirimLamaran;

    // Tab 2: Kelola & Seleksi Pelamar
    private JComboBox<TimLomba> cbTimKelola;
    private JLabel lblStatusTim;
    private DefaultTableModel tableModel;
    private JTable tblPelamar;
    private JComboBox<StatusLamaran> cbStatusKeputusan;

    public RecruitmentPanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Ajukan Lamaran Tim", buildApplyTab());
        tabs.addTab("Kelola Pelamar Tim", buildManageTab());

        add(tabs, BorderLayout.CENTER);
        loadAllData();
    }

    private JPanel buildApplyTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        cbTimApply = new JComboBox<>();
        cbRoleTersedia = new JComboBox<>();
        txtKandidatId = new JTextField("2");
        txtPesan = new JTextArea(4, 28);
        txtPesan.setLineWrap(true);
        lblInfoTim = new JLabel("-");
        lblInfoTim.setForeground(new Color(31, 45, 107));

        btnKirimLamaran = new JButton("Kirim Lamaran");
        btnKirimLamaran.setBackground(new Color(31, 45, 107));
        btnKirimLamaran.setForeground(Color.WHITE);

        int r = 0;
        g.gridx = 0; g.gridy = r; g.weightx = 0.25;
        form.add(new JLabel("Pilih Tim Lomba:"), g);
        g.gridx = 1; g.weightx = 0.75;
        form.add(cbTimApply, g);

        r++; g.gridx = 1; g.gridy = r;
        form.add(lblInfoTim, g);

        r++; g.gridx = 0; g.gridy = r;
        form.add(new JLabel("ID Mahasiswa (Kandidat):"), g);
        g.gridx = 1;
        form.add(txtKandidatId, g);

        r++; g.gridx = 0; g.gridy = r;
        form.add(new JLabel("Posisi / Role Tersedia:"), g);
        g.gridx = 1;
        form.add(cbRoleTersedia, g);

        r++; g.gridx = 0; g.gridy = r; g.anchor = GridBagConstraints.NORTH;
        form.add(new JLabel("Pesan Lamaran:"), g);
        g.gridx = 1;
        form.add(new JScrollPane(txtPesan), g);

        r++; g.gridx = 1; g.gridy = r;
        form.add(btnKirimLamaran, g);

        panel.add(form, BorderLayout.NORTH);

        cbTimApply.addActionListener(e -> updateApplyFormState());
        btnKirimLamaran.addActionListener(e -> handleSubmitLamaran());
        return panel;
    }

    private JPanel buildManageTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        cbTimKelola = new JComboBox<>();
        cbTimKelola.setPreferredSize(new Dimension(350, 28));
        lblStatusTim = new JLabel("Status: -");
        lblStatusTim.setFont(new Font("SansSerif", Font.BOLD, 12));
        JButton btnRefresh = new JButton("Refresh");

        topBar.add(new JLabel("Tim Saya:"));
        topBar.add(cbTimKelola);
        topBar.add(lblStatusTim);
        topBar.add(btnRefresh);

        String[] cols = {"ID", "Nama Pelamar", "Posisi Dilamar", "Portofolio", "Pesan", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPelamar = new JTable(tableModel);
        tblPelamar.setRowHeight(26);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        cbStatusKeputusan = new JComboBox<>(StatusLamaran.values());
        JButton btnSimpan = new JButton("Simpan Keputusan");
        btnSimpan.setBackground(new Color(31, 45, 107));
        btnSimpan.setForeground(Color.WHITE);

        bottomBar.add(new JLabel("Ubah Status:"));
        bottomBar.add(cbStatusKeputusan);
        bottomBar.add(btnSimpan);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblPelamar), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        cbTimKelola.addActionListener(e -> loadPelamarTable());
        btnRefresh.addActionListener(e -> loadAllData());
        btnSimpan.addActionListener(e -> handleUpdateStatus());
        return panel;
    }

    private void loadAllData() {
        try {
            List<TimLomba> timList = repository.findAllTim();
            cbTimApply.removeAllItems();
            cbTimKelola.removeAllItems();
            for (TimLomba tim : timList) {
                cbTimApply.addItem(tim);
                cbTimKelola.addItem(tim);
            }
            updateApplyFormState();
            loadPelamarTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data tim: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateApplyFormState() {
        TimLomba tim = (TimLomba) cbTimApply.getSelectedItem();
        cbRoleTersedia.removeAllItems();
        if (tim == null) return;

        for (KebutuhanRole role : tim.getDaftarRole()) {
            if (role.getKuotaTersedia() > 0) {
                cbRoleTersedia.addItem(role);
            }
        }

        boolean canApply = tim.isOpen() && cbRoleTersedia.getItemCount() > 0;
        lblInfoTim.setText("Ketua: " + tim.getNamaKetua() + " | Kuota: " + tim.getJumlahDiterima() + "/" + tim.getJumlahAnggota()
                + " | Status: " + tim.getStatusTim().toUpperCase());
        btnKirimLamaran.setEnabled(canApply);
    }

    private void handleSubmitLamaran() {
        TimLomba tim = (TimLomba) cbTimApply.getSelectedItem();
        KebutuhanRole role = (KebutuhanRole) cbRoleTersedia.getSelectedItem();
        if (tim == null || role == null) return;

        try {
            int kandidatId = Integer.parseInt(txtKandidatId.getText().trim());
            LamaranAnggota lamaran = new LamaranAnggota(tim.getId(), kandidatId, role.getNamaRole(), txtPesan.getText());
            repository.ajukanLamaran(lamaran);

            JOptionPane.showMessageDialog(this, "Lamaran berhasil diajukan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            txtPesan.setText("");
            loadAllData();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "ID Mahasiswa harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mengajukan Lamaran", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPelamarTable() {
        TimLomba tim = (TimLomba) cbTimKelola.getSelectedItem();
        tableModel.setRowCount(0);
        currentLamaranList.clear();
        if (tim == null) return;

        lblStatusTim.setText("Kuota: " + tim.getJumlahDiterima() + "/" + tim.getJumlahAnggota()
                + " | Status: " + tim.getStatusTim().toUpperCase());
        try {
            currentLamaranList = repository.findLamaranByTim(tim.getId());
            for (LamaranAnggota la : currentLamaranList) {
                tableModel.addRow(new Object[]{
                    la.getId(),
                    la.getNamaKandidat(),
                    la.getPosisiDilamar(),
                    la.getPortofolioKandidat() != null ? la.getPortofolioKandidat() : "-",
                    la.getPesanLamaran(),
                    la.getStatus().name()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar pelamar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateStatus() {
        int row = tblPelamar.getSelectedRow();
        if (row < 0 || row >= currentLamaranList.size()) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu pelamar di tabel.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LamaranAnggota selected = currentLamaranList.get(row);
        StatusLamaran newStatus = (StatusLamaran) cbStatusKeputusan.getSelectedItem();

        try {
            String msg = repository.ubahStatusLamaran(selected.getId(), selected.getTimId(), newStatus);
            JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            loadAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}

