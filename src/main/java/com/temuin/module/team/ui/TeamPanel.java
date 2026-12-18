
package com.temuin.module.team.ui;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.competition.repository.JdbcLombaRepository;
import com.temuin.module.competition.repository.LombaRepository;
import com.temuin.module.team.model.MahasiswaOption;
import com.temuin.module.team.repository.JdbcTimRepository;
import com.temuin.module.team.repository.MahasiswaRepository;
import com.temuin.module.team.service.TimException;
import com.temuin.module.team.service.TimService;
import com.temuin.shared.model.TimLomba;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeamPanel extends JPanel {

    private static final Color NAVY = new Color(31, 45, 107);
    private static final Color LIGHT_BG = new Color(247, 248, 252);

    private int ketuaId;

    private final TimService timService;
private final MahasiswaRepository mahasiswaRepository;
private final LombaRepository lombaRepository;;

    private final List<TimLomba> daftarTim = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable tableTim;
    private JLabel lblRingkasan;
    private JButton btnBuatTim;

    // ================= CONSTRUCTOR =================

   public TeamPanel(
        TimService timService,
        MahasiswaRepository mahasiswaRepository,
        LombaRepository lombaRepository
) {
    this.timService = timService;
    this.mahasiswaRepository = mahasiswaRepository;
    this.lombaRepository = lombaRepository;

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
        judul.setFont(new Font("SansSerif", Font.BOLD, 21));
        judul.setForeground(NAVY);

        JLabel keterangan = new JLabel(
                "Pilih ID mahasiswa untuk masuk ke Modul Team."
        );

        JComboBox<MahasiswaOption> cbMahasiswa =
                new JComboBox<>();

        JButton btnLanjutkan = tombolUtama("Lanjutkan");

        form.add(judul);
        form.add(keterangan);
        form.add(cbMahasiswa);
        form.add(btnLanjutkan);

        utama.add(form);

        add(utama, BorderLayout.CENTER);

        try {

            List<MahasiswaOption> mahasiswa =
        mahasiswaRepository.findAll();

            for (MahasiswaOption data : mahasiswa) {
                cbMahasiswa.addItem(data);
            }

            if (mahasiswa.isEmpty()) {

                btnLanjutkan.setEnabled(false);

                JOptionPane.showMessageDialog(
                        this,
                        "Data mahasiswa belum ditemukan.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException ex) {

            btnLanjutkan.setEnabled(false);

            tampilkanError(
                    "Gagal mengambil data mahasiswa.\n"
                            + ex.getMessage()
            );
        }

        btnLanjutkan.addActionListener(e -> {

            MahasiswaOption pilihan =
                    (MahasiswaOption) cbMahasiswa.getSelectedItem();

            if (pilihan == null) {

                tampilkanPeringatan(
                        "Silakan pilih mahasiswa terlebih dahulu."
                );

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
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Kelola tim lomba dan informasi rekrutmen anggota."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 105, 120));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 3));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);

        header.add(text, BorderLayout.WEST);

        lblRingkasan = new JLabel("Ketua ID: " + ketuaId);
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRingkasan.setForeground(NAVY);

        header.add(lblRingkasan, BorderLayout.EAST);

        return header;
    }

    // ================= CONTENT =================

    private JPanel buildContent() {

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);

        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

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
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableTim = new JTable(tableModel);
        tableTim.setRowHeight(28);

        tableTim.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tableTim.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tableTim.getTableHeader().setBackground(
                new Color(235, 238, 248)
        );

        tableTim.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        tableTim.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(tableTim);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 223, 232)
                )
        );

        content.add(toolbar, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        // Tombol membuka form baru
        btnBuatTim.addActionListener(e -> dialogTim(null));

        // Tombol mengedit tim terpilih
        btnEdit.addActionListener(e -> editTimTerpilih());

        // Tombol menutup pendaftaran tim
        btnTutup.addActionListener(e -> tutupTimTerpilih());

        // Tombol memuat ulang data
        btnRefresh.addActionListener(e -> muatDaftarTim());

        // Tombol mengganti mahasiswa
        btnGantiMahasiswa.addActionListener(e -> {

            int hasil = JOptionPane.showConfirmDialog(
                    this,
                    "Kembali ke pilihan mahasiswa?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
            );

            if (hasil == JOptionPane.YES_OPTION) {
                tampilkanPilihanMahasiswa();
            }
        });

        tableTim.getSelectionModel().addListSelectionListener(
                e -> perbaruiStatusTombol(btnEdit, btnTutup)
        );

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

            boolean punyaTimAktif =
                    timService.punyaTimAktif(ketuaId);

            btnBuatTim.setEnabled(!punyaTimAktif);

            if (punyaTimAktif) {

                btnBuatTim.setToolTipText(
                        "Tutup pendaftaran tim sebelumnya untuk membuat tim baru."
                );

            } else {

                btnBuatTim.setToolTipText("Buat tim baru.");
            }

        } catch (TimException ex) {

            btnBuatTim.setEnabled(false);

            tampilkanError(
                    "Gagal memeriksa status tim.\n"
                            + ex.getMessage()
            );
        }
    }

    private JButton tombolUtama(String teks) {

        JButton button = new JButton(teks);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));

        return button;
    }

    private JButton tombolBiasa(String teks) {

        JButton button = new JButton(teks);

        button.setFont(new Font("SansSerif", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 12, 8, 12));

        return button;
    }

    // ================= LOAD DATA =================

    private void muatDaftarTim() {

        try {

            daftarTim.clear();

            daftarTim.addAll(
                    timService.daftarTimKetua(ketuaId)
            );

            tableModel.setRowCount(0);

            for (TimLomba tim : daftarTim) {

                tableModel.addRow(new Object[]{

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
                            + " | Total tim: " + daftarTim.size()
            );

            perbaruiTombolBuatTim();

        } catch (TimException ex) {

            tampilkanError(
                    "Gagal memuat daftar tim.\n"
                            + ex.getMessage()
            );

        } catch (RuntimeException ex) {

            tampilkanError(
                    "Terjadi kesalahan saat memuat data.\n"
                            + ex.getMessage()
            );
        }
    }

  private String labelStatus(TimLomba tim) {

    if (!tim.getAturanStatus().bolehMenerimaAnggota()) {
        return tim.getAturanStatus().getLabelStatus();
    }

    if (tim.getJumlahDiterima() >= tim.getJumlahAnggota()) {
        return "Kuota Penuh";
    }

    return tim.getAturanStatus().getLabelStatus();
}

    private String nilaiAtauStrip(String nilai) {

        return nilai == null || nilai.isBlank()
                ? "-"
                : nilai;
    }

    // ================= SELECT TEAM =================

    private TimLomba timTerpilih() {

        int selectedViewRow = tableTim.getSelectedRow();

        if (selectedViewRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih tim terlebih dahulu.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return null;
        }

        int selectedModelRow =
                tableTim.convertRowIndexToModel(selectedViewRow);

        int id = (int) tableModel.getValueAt(selectedModelRow, 0);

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

      if (!tim.getAturanStatus().bolehMenerimaAnggota()) {
    JOptionPane.showMessageDialog(
            this,
            "Pendaftaran tim ini tidak sedang dibuka.",
            "Informasi",
            JOptionPane.INFORMATION_MESSAGE
    );
    return;
}

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Tutup pendaftaran untuk tim '"
                        + tim.getNamaTim() + "'?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            timService.tutupTim(tim.getId(), ketuaId);

            JOptionPane.showMessageDialog(
                    this,
                    "Pendaftaran tim berhasil ditutup.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            muatDaftarTim();

        } catch (TimException ex) {

            tampilkanError(
                    "Gagal menutup pendaftaran.\n"
                            + ex.getMessage()
            );
        }
    }

    // ================= FORM TEAM =================

    private void dialogTim(TimLomba timLama) {

        try {

            // TeamPanel hanya menyiapkan data lomba untuk form.
            List<InfoLomba> daftarLomba =
                  lombaRepository.findAll();

            TimFormDialog dialog = new TimFormDialog(
                    SwingUtilities.getWindowAncestor(this),
                    timService,
                    ketuaId,
                    timLama,
                    daftarLomba
            );

            // Muat ulang tabel hanya jika penyimpanan berhasil.
            if (dialog.tampilkan()) {
                muatDaftarTim();
            }

        } catch (RuntimeException ex) {

            tampilkanError(
                    "Daftar kompetisi gagal dimuat.\n"
                            + ex.getMessage()
            );
        }
    }

    // ================= MESSAGE =================

    private void tampilkanPeringatan(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Periksa Data",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Terjadi Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
