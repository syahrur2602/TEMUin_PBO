package com.temuin.module.competition.ui;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.service.LombaException;
import com.temuin.module.competition.service.LombaService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// Tampilan kelola informasi lomba. Hanya menampilkan data dan meneruskan
// aksi ke LombaService: tidak ada SQL dan tidak ada validasi di sini.
public class LombaFrame extends JFrame {

    private LombaService service;

    private JTextField txtId = new JTextField();
    private JTextField txtJudul = new JTextField();
    private JTextField txtKategori = new JTextField();
    private JTextField txtTanggal = new JTextField();
    private JTextField txtPoster = new JTextField();
    private JTextField txtLink = new JTextField();
    private JTextArea txaDeskripsi = new JTextArea();
    private JTextField txtCari = new JTextField();
    private JTable tblLomba = new JTable();

    private JButton btnPilihPoster = new JButton("Pilih...");
    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnTambahBaru = new JButton("Tambah Baru");
    private JButton btnHapus = new JButton("Hapus");
    private JButton btnCari = new JButton("Cari");

    // DIP: service diberikan dari luar lewat constructor
    public LombaFrame(LombaService service) {
        this.service = service;
        setTitle("TEMUin - Kelola Informasi Lomba");
        setSize(760, 640);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null); // null untuk set posisi manual

        susunKomponen();
        pasangEvent();

        tampilkanData();
        kosongkanForm();
    }

    private void susunKomponen() {
        tambahLabel("ID", 20);
        txtId.setBounds(240, 20, 80, 25);
        txtId.setEditable(false);
        add(txtId);

        tambahLabel("Judul", 55);
        txtJudul.setBounds(240, 55, 480, 25);
        add(txtJudul);

        tambahLabel("Kategori (pisah koma)", 90);
        txtKategori.setBounds(240, 90, 480, 25);
        add(txtKategori);

        tambahLabel("Tanggal penutupan (yyyy-MM-dd)", 125);
        txtTanggal.setBounds(240, 125, 150, 25);
        add(txtTanggal);

        tambahLabel("Poster", 160);
        txtPoster.setBounds(240, 160, 370, 25);
        txtPoster.setEditable(false);
        add(txtPoster);
        btnPilihPoster.setBounds(620, 160, 100, 25);
        add(btnPilihPoster);

        tambahLabel("Link detail", 195);
        txtLink.setBounds(240, 195, 480, 25);
        add(txtLink);

        tambahLabel("Deskripsi", 230);
        txaDeskripsi.setLineWrap(true);
        txaDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDeskripsi = new JScrollPane(txaDeskripsi);
        scrollDeskripsi.setBounds(240, 230, 480, 70);
        add(scrollDeskripsi);

        btnSimpan.setBounds(240, 315, 100, 28);
        add(btnSimpan);
        btnTambahBaru.setBounds(350, 315, 120, 28);
        add(btnTambahBaru);
        btnHapus.setBounds(480, 315, 100, 28);
        add(btnHapus);

        JLabel lblCari = new JLabel("Cari judul");
        lblCari.setBounds(20, 365, 100, 25);
        add(lblCari);
        txtCari.setBounds(120, 365, 490, 25);
        add(txtCari);
        btnCari.setBounds(620, 365, 100, 25);
        add(btnCari);

        tblLomba.setDefaultEditor(Object.class, null); // isi tabel tidak bisa diketik langsung
        JScrollPane scrollTabel = new JScrollPane(tblLomba);
        scrollTabel.setBounds(20, 400, 700, 180);
        add(scrollTabel);
    }

    private void tambahLabel(String teks, int y) {
        JLabel label = new JLabel(teks);
        label.setBounds(20, y, 210, 25);
        add(label);
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnTambahBaru.addActionListener(e -> kosongkanForm());
        btnHapus.addActionListener(e -> hapus());
        btnCari.addActionListener(e -> cari());
        btnPilihPoster.addActionListener(e -> pilihPoster());
        tblLomba.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());
    }

    private void kosongkanForm() {
        txtId.setText("0");
        txtJudul.setText("");
        txtKategori.setText("");
        txtTanggal.setText("");
        txtPoster.setText("");
        txtLink.setText("");
        txaDeskripsi.setText("");
        tblLomba.clearSelection();
        txtJudul.requestFocus();
    }

    private void tampilkan(List<InfoLomba> daftar) {
        String[] kolom = {"ID", "Judul", "Kategori", "Tanggal Penutupan", "Status"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        for (InfoLomba l : daftar) {
            Object[] baris = {
                l.getId(), l.getJudul(), l.getKategori(),
                l.getTanggalPenutupan(), service.labelStatus(l)
            };
            model.addRow(baris);
        }
        tblLomba.setModel(model);
        tblLomba.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblLomba.getColumnModel().getColumn(1).setPreferredWidth(220);
        tblLomba.getColumnModel().getColumn(4).setPreferredWidth(200);
    }

    private void tampilkanData() {
        try {
            tampilkan(service.semua());
        } catch (LombaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void simpan() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-31.");
            txtTanggal.requestFocus();
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText());
            InfoLomba lomba;
            if (id == 0) {
                // admin_id dikosongkan sampai ada modul login admin
                lomba = new InfoLomba(null, txtJudul.getText(), txaDeskripsi.getText(),
                        txtKategori.getText(), tanggal, txtPoster.getText(), txtLink.getText());
            } else {
                lomba = service.ambil(id);
                lomba.setJudul(txtJudul.getText());
                lomba.setDeskripsi(txaDeskripsi.getText());
                lomba.setKategori(txtKategori.getText());
                lomba.setTanggalPenutupan(tanggal);
                lomba.setPoster(txtPoster.getText());
                lomba.setLinkDetail(txtLink.getText());
            }
            InfoLomba tersimpan = service.simpan(lomba);
            tampilkanData();
            txtId.setText(String.valueOf(tersimpan.getId()));
            JOptionPane.showMessageDialog(this, "Data lomba tersimpan.");
        } catch (LombaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void hapus() {
        int row = tblLomba.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus lomba ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        int id = (int) tblLomba.getValueAt(row, 0);
        try {
            service.hapus(id);
            tampilkanData();
            kosongkanForm();
        } catch (LombaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void cari() {
        try {
            tampilkan(service.cari(txtCari.getText()));
        } catch (LombaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void pilihPoster() {
        JFileChooser chooser = new JFileChooser();
        int hasil = chooser.showOpenDialog(this);
        if (hasil == JFileChooser.APPROVE_OPTION) {
            txtPoster.setText(chooser.getSelectedFile().getName());
        }
    }

    private void isiFormDariTabel() {
        int row = tblLomba.getSelectedRow();
        if (row < 0) {
            return;
        }
        int id = (int) tblLomba.getValueAt(row, 0);
        try {
            InfoLomba l = service.ambil(id);
            txtId.setText(String.valueOf(l.getId()));
            txtJudul.setText(l.getJudul());
            txtKategori.setText(l.getKategori());
            txtTanggal.setText(l.getTanggalPenutupan().toString());
            txtPoster.setText(l.getPoster());
            txtLink.setText(l.getLinkDetail());
            txaDeskripsi.setText(l.getDeskripsi());
        } catch (LombaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}