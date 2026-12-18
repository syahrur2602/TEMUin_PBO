
package com.temuin.module.team.ui;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.repository.JdbcLombaRepository;
import com.temuin.module.team.model.MahasiswaOption;
import com.temuin.module.team.repository.JdbcTimRepository;
import com.temuin.module.team.service.TimException;
import com.temuin.module.team.service.TimService;
import com.temuin.shared.model.TimLomba;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TeamPanel extends JPanel {

        private static final Color NAVY = new Color(31, 45, 107);

        private static final Color LIGHT_BG = new Color(247, 248, 252);

        private int ketuaId;

        private final JdbcTimRepository repository;
        private final TimService timService;

        private final List<TimLomba> daftarTim = new ArrayList<>();

        private DefaultTableModel tableModel;
        private JTable tableTim;
        private JLabel lblRingkasan;
        private JButton btnBuatTim;

        // ================= CONSTRUCTOR =================

        public TeamPanel() {

                repository = new JdbcTimRepository();
                timService = new TimService(repository);

                setLayout(new BorderLayout());
                setBackground(LIGHT_BG);

                tampilkanPilihanMahasiswa();
        }

        // ================= PILIH MAHASISWA =================

        private void tampilkanPilihanMahasiswa() {

                removeAll();

                JPanel utama = new JPanel(new GridBagLayout());
                utama.setBackground(LIGHT_BG);

                JPanel form = new JPanel();
                form.setLayout(new GridLayout(4, 1, 8, 8));
                form.setBackground(Color.WHITE);
                form.setBorder(new EmptyBorder(25, 30, 25, 30));

                JLabel judul = new JLabel("Pilih Mahasiswa");
                judul.setFont(
                                new Font("SansSerif", Font.BOLD, 21));
                judul.setForeground(NAVY);

                JLabel keterangan = new JLabel(
                                "Pilih ID mahasiswa untuk masuk ke Modul Team.");

                JComboBox<MahasiswaOption> cbMahasiswa = new JComboBox<>();

                JButton btnLanjutkan = tombolUtama("Lanjutkan");

                form.add(judul);
                form.add(keterangan);
                form.add(cbMahasiswa);
                form.add(btnLanjutkan);

                utama.add(form);

                add(utama, BorderLayout.CENTER);

                // Memuat mahasiswa dari database
                try {

                        List<MahasiswaOption> mahasiswa = repository.getDaftarMahasiswa();

                        for (MahasiswaOption data : mahasiswa) {
                                cbMahasiswa.addItem(data);
                        }

                        if (mahasiswa.isEmpty()) {
                                btnLanjutkan.setEnabled(false);

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Data mahasiswa belum ditemukan.",
                                                "Informasi",
                                                JOptionPane.INFORMATION_MESSAGE);
                        }

                } catch (SQLException ex) {

                        btnLanjutkan.setEnabled(false);

                        tampilkanError(
                                        "Gagal mengambil data mahasiswa.\n"
                                                        + ex.getMessage());
                }

                // Tombol lanjutkan
                btnLanjutkan.addActionListener(e -> {

                        MahasiswaOption pilihan = (MahasiswaOption) cbMahasiswa.getSelectedItem();

                        if (pilihan == null) {

                                tampilkanPeringatan(
                                                "Silakan pilih mahasiswa terlebih dahulu.");

                                return;
                        }

                        ketuaId = pilihan.getId();

                        tampilkanHalamanTeam();
                });

                revalidate();
                repaint();
        }

        // ================= HALAMAN TEAM =================

        private void tampilkanHalamanTeam() {

                removeAll();

                setLayout(new BorderLayout(12, 12));
                setBorder(new EmptyBorder(16, 16, 16, 16));
                setBackground(LIGHT_BG);

                add(buildHeader(), BorderLayout.NORTH);
                add(buildContent(), BorderLayout.CENTER);

                muatDaftarTim();

                revalidate();
                repaint();
        }

        // ================= HEADER =================

        private JPanel buildHeader() {

                JPanel header = new JPanel(new BorderLayout(8, 4));

                header.setOpaque(false);

                JLabel title = new JLabel("Manajemen Tim");

                title.setFont(
                                new Font("SansSerif", Font.BOLD, 21));

                title.setForeground(NAVY);

                JLabel subtitle = new JLabel(
                                "Kelola tim lomba dan informasi rekrutmen anggota.");

                subtitle.setFont(
                                new Font("SansSerif", Font.PLAIN, 12));

                subtitle.setForeground(
                                new Color(100, 105, 120));

                JPanel text = new JPanel(new GridLayout(2, 1, 0, 3));

                text.setOpaque(false);
                text.add(title);
                text.add(subtitle);

                header.add(text, BorderLayout.WEST);

                lblRingkasan = new JLabel("Ketua ID: " + ketuaId);

                lblRingkasan.setFont(
                                new Font("SansSerif", Font.BOLD, 12));

                lblRingkasan.setForeground(NAVY);

                header.add(lblRingkasan, BorderLayout.EAST);

                return header;
        }

        // ================= CONTENT =================

        private JPanel buildContent() {

                JPanel content = new JPanel(new BorderLayout(10, 10));

                content.setOpaque(false);

                JPanel toolbar = new JPanel(
                                new FlowLayout(FlowLayout.LEFT, 8, 0));

                toolbar.setOpaque(false);

                btnBuatTim = tombolUtama("+ Buat Tim");

                JButton btnEdit = tombolBiasa("Edit Tim");

                JButton btnTutup = tombolBiasa("Tutup Pendaftaran");

                JButton btnRefresh = tombolBiasa("Refresh");

                JButton btnGantiMahasiswa = tombolBiasa("Ganti Mahasiswa");

                toolbar.add(btnBuatTim);
                toolbar.add(btnEdit);
                toolbar.add(btnTutup);
                toolbar.add(btnRefresh);
                toolbar.add(btnGantiMahasiswa);

                String[] kolom = {
                                "ID",
                                "Nama Tim",
                                "Kompetisi",
                                "Kategori",
                                "Anggota",
                                "Penutupan",
                                "Status"
                };

                tableModel = new DefaultTableModel(kolom, 0) {

                        @Override
                        public boolean isCellEditable(
                                        int row,
                                        int column) {
                                return false;
                        }
                };

                tableTim = new JTable(tableModel);

                tableTim.setRowHeight(28);

                tableTim.setSelectionMode(
                                ListSelectionModel.SINGLE_SELECTION);

                tableTim.getTableHeader().setFont(
                                new Font("SansSerif", Font.BOLD, 12));

                tableTim.getTableHeader().setBackground(
                                new Color(235, 238, 248));

                tableTim.setFont(
                                new Font("SansSerif", Font.PLAIN, 12));

                tableTim.setAutoCreateRowSorter(true);

                JScrollPane scroll = new JScrollPane(tableTim);

                scroll.setBorder(
                                BorderFactory.createLineBorder(
                                                new Color(220, 223, 232)));

                content.add(toolbar, BorderLayout.NORTH);
                content.add(scroll, BorderLayout.CENTER);

                btnBuatTim.addActionListener(
                                e -> dialogTim(null));

                btnEdit.addActionListener(
                                e -> editTimTerpilih());

                btnTutup.addActionListener(
                                e -> tutupTimTerpilih());

                btnRefresh.addActionListener(
                                e -> muatDaftarTim());

                btnGantiMahasiswa.addActionListener(e -> {
                        int hasil = JOptionPane.showConfirmDialog(
                                        this,
                                        "Kembali ke pilihan mahasiswa?",
                                        "Konfirmasi",
                                        JOptionPane.YES_NO_OPTION);

                        if (hasil == JOptionPane.YES_OPTION) {
                                tampilkanPilihanMahasiswa();
                        }
                });

                tableTim.getSelectionModel()
                                .addListSelectionListener(
                                                e -> perbaruiStatusTombol(
                                                                btnEdit,
                                                                btnTutup));

                perbaruiStatusTombol(btnEdit, btnTutup);

                return content;
        }

        // ================= BUTTON =================

        private void perbaruiStatusTombol(
                        JButton btnEdit,
                        JButton btnTutup) {
                boolean terpilih = tableTim.getSelectedRow() >= 0;

                btnEdit.setEnabled(terpilih);
                btnTutup.setEnabled(terpilih);
        }

        private void perbaruiTombolBuatTim() {
                try {
                        boolean punyaTimAktif = timService.punyaTimAktif(ketuaId);

                        btnBuatTim.setEnabled(!punyaTimAktif);

                        if (punyaTimAktif) {
                                btnBuatTim.setToolTipText(
                                                "Tutup pendaftaran tim sebelumnya untuk membuat tim baru.");
                        } else {
                                btnBuatTim.setToolTipText(
                                                "Buat tim baru.");
                        }

                } catch (TimException ex) {
                        btnBuatTim.setEnabled(false);

                        tampilkanError(
                                        "Gagal memeriksa status tim.\n"
                                                        + ex.getMessage());
                }
        }

        private JButton tombolUtama(String teks) {

                JButton button = new JButton(teks);

                button.setFont(
                                new Font("SansSerif", Font.BOLD, 12));

                button.setBackground(NAVY);
                button.setForeground(Color.WHITE);
                button.setFocusPainted(false);

                button.setBorder(
                                new EmptyBorder(8, 14, 8, 14));

                return button;
        }

        private JButton tombolBiasa(String teks) {

                JButton button = new JButton(teks);

                button.setFont(
                                new Font("SansSerif", Font.PLAIN, 12));

                button.setFocusPainted(false);

                button.setBorder(
                                new EmptyBorder(8, 12, 8, 12));

                return button;
        }

        // ================= LOAD DATA =================

        private void muatDaftarTim() {

                try {

                        daftarTim.clear();

                        daftarTim.addAll(
                                        timService.daftarTimKetua(ketuaId));

                        tableModel.setRowCount(0);

                        for (TimLomba tim : daftarTim) {

                                tableModel.addRow(new Object[] {

                                                tim.getId(),

                                                tim.getNamaTim(),

                                                tim.getNamaLomba(),

                                                nilaiAtauStrip(tim.getKategori()),

                                                tim.getJumlahDiterima()
                                                                + " / "
                                                                + tim.getJumlahAnggota(),

                                                tim.getTanggalPenutupan(),

                                                labelStatus(tim)
                                });
                        }

                        lblRingkasan.setText(
                                        "Ketua ID: " + ketuaId
                                                        + " | Total tim: "
                                                        + daftarTim.size());
                        perbaruiTombolBuatTim();

                } catch (TimException ex) {

                        tampilkanError(
                                        "Gagal memuat daftar tim.\n"
                                                        + ex.getMessage());

                } catch (RuntimeException ex) {

                        tampilkanError(
                                        "Terjadi kesalahan saat memuat data.\n"
                                                        + ex.getMessage());
                }
        }

        private String labelStatus(TimLomba tim) {

                if ("banned".equalsIgnoreCase(
                                tim.getStatusTim())) {
                        return "Diblokir";
                }

                if ("closed".equalsIgnoreCase(
                                tim.getStatusTim())) {
                        return "Ditutup";
                }

                if (tim.getJumlahDiterima() >= tim.getJumlahAnggota()) {
                        return "Kuota Penuh";
                }

                return "Dibuka";
        }

        // ================= SELECT TEAM =================

        private TimLomba timTerpilih() {

                int selectedViewRow = tableTim.getSelectedRow();

                if (selectedViewRow < 0) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Pilih tim terlebih dahulu.",
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);

                        return null;
                }

                int selectedModelRow = tableTim.convertRowIndexToModel(
                                selectedViewRow);

                int id = (int) tableModel.getValueAt(
                                selectedModelRow, 0);

                for (TimLomba tim : daftarTim) {

                        if (tim.getId() == id) {
                                return tim;
                        }
                }

                return null;
        }

        // ================= EDIT TEAM =================

        private void editTimTerpilih() {

                TimLomba tim = timTerpilih();

                if (tim == null) {
                        return;
                }

                dialogTim(tim);
        }

        // ================= CLOSE TEAM =================

        private void tutupTimTerpilih() {

                TimLomba tim = timTerpilih();

                if (tim == null) {
                        return;
                }

                if (!"open".equalsIgnoreCase(
                                tim.getStatusTim())) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Pendaftaran tim ini tidak sedang dibuka.",
                                        "Informasi",
                                        JOptionPane.INFORMATION_MESSAGE);

                        return;
                }

                int konfirmasi = JOptionPane.showConfirmDialog(
                                this,
                                "Tutup pendaftaran untuk tim '"
                                                + tim.getNamaTim() + "'?",
                                "Konfirmasi",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);

                if (konfirmasi != JOptionPane.YES_OPTION) {
                        return;
                }

                try {

                        timService.tutupTim(
                                        tim.getId(),
                                        ketuaId);

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Pendaftaran tim berhasil ditutup.",
                                        "Berhasil",
                                        JOptionPane.INFORMATION_MESSAGE);

                        muatDaftarTim();

                } catch (TimException ex) {

                        tampilkanError(
                                        "Gagal menutup pendaftaran.\n"
                                                        + ex.getMessage());
                }
        }

        // ================= TEAM FORM =================

        private void dialogTim(TimLomba timLama) {

                boolean modeEdit = timLama != null;

                JTextField txtNamaTim = new JTextField(
                                modeEdit
                                                ? nilaiAtauKosong(
                                                                timLama.getNamaTim())
                                                : "",
                                24);

                JTextField txtNamaLomba = new JTextField(
                                modeEdit
                                                ? nilaiAtauKosong(
                                                                timLama.getNamaLomba())
                                                : "",
                                24);

                JComboBox<InfoLomba> cbLomba = new JComboBox<>();

                cbLomba.setRenderer(
                                new DefaultListCellRenderer() {

                                        @Override
                                        public Component getListCellRendererComponent(
                                                        JList<?> list,
                                                        Object value,
                                                        int index,
                                                        boolean isSelected,
                                                        boolean cellHasFocus) {

                                                super.getListCellRendererComponent(
                                                                list,
                                                                value,
                                                                index,
                                                                isSelected,
                                                                cellHasFocus);

                                                setText(
                                                                value instanceof InfoLomba lomba
                                                                                ? lomba.getJudul()
                                                                                : "-- Tidak dihubungkan --");

                                                return this;
                                        }
                                });

                cbLomba.addItem(null);

                try {

                        List<InfoLomba> daftarLomba = new JdbcLombaRepository().findAll();

                        for (InfoLomba lomba : daftarLomba) {

                                cbLomba.addItem(lomba);

                                if (modeEdit
                                                && timLama.getLombaId() == lomba.getId()) {

                                        cbLomba.setSelectedItem(lomba);
                                }
                        }

                } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Daftar kompetisi gagal dimuat.\n"
                                                        + ex.getMessage(),
                                        "Peringatan",
                                        JOptionPane.WARNING_MESSAGE);
                }

                cbLomba.addActionListener(e -> {

                        InfoLomba pilihan = (InfoLomba) cbLomba.getSelectedItem();

                        if (pilihan != null) {
                                txtNamaLomba.setText(pilihan.getJudul());
                        }
                });

                JComboBox<String> cbKategori = new JComboBox<>(
                                new String[] { "IT", "Non-IT" });

                if (modeEdit) {
                        cbKategori.setSelectedItem(
                                        timLama.getKategori());
                }

                JTextField txtJumlahAnggota = new JTextField(
                                modeEdit
                                                ? String.valueOf(
                                                                timLama.getJumlahAnggota())
                                                : "4",
                                24);

                JTextField txtTanggal = new JTextField(
                                modeEdit
                                                ? String.valueOf(
                                                                timLama.getTanggalPenutupan())
                                                : LocalDate.now()
                                                                .plusDays(14).toString(),
                                24);

                JTextField txtGambar = new JTextField(
                                modeEdit
                                                ? nilaiAtauKosong(
                                                                timLama.getGambar())
                                                : "",
                                18);

                JTextField txtSkills = new JTextField(
                                modeEdit
                                                ? nilaiAtauKosong(
                                                                timLama.getSkillsDibutuhkan())
                                                : "",
                                24);

                JTextArea txtDeskripsi = new JTextArea(
                                modeEdit
                                                ? nilaiAtauKosong(
                                                                timLama.getDeskripsi())
                                                : "",
                                4,
                                24);

                txtDeskripsi.setLineWrap(true);
                txtDeskripsi.setWrapStyleWord(true);

                JButton btnPilihGambar = tombolBiasa("Pilih");

                btnPilihGambar.addActionListener(e -> {

                        JFileChooser chooser = new JFileChooser();

                        chooser.setDialogTitle(
                                        "Pilih gambar tim");

                        chooser.setFileFilter(
                                        new javax.swing.filechooser.FileNameExtensionFilter(
                                                        "Gambar JPG, JPEG, PNG, WEBP",
                                                        "jpg", "jpeg", "png", "webp"));

                        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

                                txtGambar.setText(
                                                chooser.getSelectedFile()
                                                                .getAbsolutePath());
                        }
                });

                // Form
                JPanel form = new JPanel(new GridBagLayout());

                form.setBorder(
                                new EmptyBorder(8, 8, 8, 8));

                GridBagConstraints g = new GridBagConstraints();

                g.insets = new Insets(5, 6, 5, 6);
                g.fill = GridBagConstraints.HORIZONTAL;

                int row = 0;

                tambahBaris(
                                form, g, row++,
                                "Nama Tim *",
                                txtNamaTim);

                tambahBaris(
                                form, g, row++,
                                "Pilih Kompetisi",
                                cbLomba);

                tambahBaris(
                                form, g, row++,
                                "Nama Kompetisi *",
                                txtNamaLomba);

                tambahBaris(
                                form, g, row++,
                                "Kategori *",
                                cbKategori);

                tambahBaris(
                                form, g, row++,
                                "Jumlah Anggota *",
                                txtJumlahAnggota);

                tambahBaris(
                                form, g, row++,
                                "Tanggal Penutupan *",
                                txtTanggal);

                tambahBaris(
                                form, g, row++,
                                "Skill / Posisi *",
                                txtSkills);

                JPanel gambarPanel = new JPanel(new BorderLayout(5, 0));

                gambarPanel.add(
                                txtGambar,
                                BorderLayout.CENTER);

                gambarPanel.add(
                                btnPilihGambar,
                                BorderLayout.EAST);

                tambahBaris(
                                form, g, row++,
                                "Gambar (opsional)",
                                gambarPanel);

                tambahBaris(
                                form, g, row,
                                "Deskripsi",
                                new JScrollPane(txtDeskripsi));

                JLabel bantuan = new JLabel(
                                "* Wajib diisi. Pisahkan skill/posisi "
                                                + "dengan koma. Format tanggal: YYYY-MM-DD.");

                bantuan.setFont(
                                new Font("SansSerif", Font.ITALIC, 11));

                bantuan.setForeground(
                                new Color(100, 105, 120));

                JPanel wrapper = new JPanel(new BorderLayout(4, 4));

                wrapper.add(form, BorderLayout.CENTER);
                wrapper.add(bantuan, BorderLayout.SOUTH);

                String judul = modeEdit
                                ? "Edit Tim"
                                : "Buat Tim Baru";

                int hasil = JOptionPane.showConfirmDialog(
                                this,
                                wrapper,
                                judul,
                                JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE);

                if (hasil != JOptionPane.OK_OPTION) {
                        return;
                }

                // ================= SAVE DATA =================

                try {

                        String namaTim = txtNamaTim.getText().trim();

                        String namaLomba = txtNamaLomba.getText().trim();

                        String jumlahText = txtJumlahAnggota.getText().trim();

                        String tanggalText = txtTanggal.getText().trim();

                        String skills = txtSkills.getText().trim();

                        if (namaTim.isEmpty()
                                        || namaLomba.isEmpty()
                                        || jumlahText.isEmpty()
                                        || tanggalText.isEmpty()
                                        || skills.isEmpty()) {

                                throw new IllegalArgumentException(
                                                "Lengkapi seluruh data wajib.");
                        }

                        int jumlahAnggota = Integer.parseInt(jumlahText);

                        if (jumlahAnggota <= 0) {
                                throw new IllegalArgumentException(
                                                "Jumlah anggota harus lebih dari 0.");
                        }

                        LocalDate tanggalPenutupan = LocalDate.parse(tanggalText);

                        TimLomba tim = modeEdit
                                        ? timLama
                                        : new TimLomba();

                        // ID mahasiswa yang dipilih dari dropdown
                        tim.setKetuaId(ketuaId);

                        tim.setNamaTim(namaTim);
                        tim.setNamaLomba(namaLomba);

                        InfoLomba lombaDipilih = (InfoLomba) cbLomba.getSelectedItem();

                        if (lombaDipilih != null) {

                                tim.setLombaId(
                                                lombaDipilih.getId());

                        } else if (!modeEdit) {

                                tim.setLombaId(0);
                        }

                        tim.setKategori(
                                        (String) cbKategori.getSelectedItem());

                        tim.setJumlahAnggota(jumlahAnggota);

                        tim.setTanggalPenutupan(
                                        tanggalPenutupan);

                        tim.setGambar(
                                        kosongKeNull(txtGambar.getText()));

                        tim.setSkillsDibutuhkan(skills);

                        tim.setDeskripsi(
                                        kosongKeNull(txtDeskripsi.getText()));

                        if (modeEdit) {

                                timService.editTim(tim);

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Data tim berhasil diperbarui.",
                                                "Berhasil",
                                                JOptionPane.INFORMATION_MESSAGE);

                        } else {

                                int idBaru = timService.buatTim(tim);

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Tim berhasil dibuat dengan ID "
                                                                + idBaru + ".",
                                                "Berhasil",
                                                JOptionPane.INFORMATION_MESSAGE);
                        }

                        muatDaftarTim();

                } catch (NumberFormatException ex) {

                        tampilkanPeringatan(
                                        "Jumlah anggota harus berupa angka.");

                } catch (DateTimeParseException ex) {

                        tampilkanPeringatan(
                                        "Format tanggal tidak valid. "
                                                        + "Gunakan YYYY-MM-DD.");

                } catch (IllegalArgumentException | TimException ex) {

                        tampilkanPeringatan(
                                        ex.getMessage());
                }
        }

        // ================= FORM HELPER =================

        private void tambahBaris(
                        JPanel panel,
                        GridBagConstraints g,
                        int row,
                        String label,
                        Component input) {

                g.gridy = row;

                g.gridx = 0;
                g.weightx = 0.28;

                panel.add(
                                new JLabel(label),
                                g);

                g.gridx = 1;
                g.weightx = 0.72;

                panel.add(input, g);
        }

        private String nilaiAtauKosong(String nilai) {

                return nilai == null ? "" : nilai;
        }

        private String nilaiAtauStrip(String nilai) {

                return nilai == null || nilai.isBlank()
                                ? "-"
                                : nilai;
        }

        private String kosongKeNull(String nilai) {

                String hasil = nilai == null
                                ? ""
                                : nilai.trim();

                return hasil.isEmpty() ? null : hasil;
        }

        // ================= MESSAGE =================

        private void tampilkanPeringatan(String pesan) {

                JOptionPane.showMessageDialog(
                                this,
                                pesan,
                                "Periksa Data",
                                JOptionPane.WARNING_MESSAGE);
        }

        private void tampilkanError(String pesan) {

                JOptionPane.showMessageDialog(
                                this,
                                pesan,
                                "Terjadi Kesalahan",
                                JOptionPane.ERROR_MESSAGE);
        }
}
