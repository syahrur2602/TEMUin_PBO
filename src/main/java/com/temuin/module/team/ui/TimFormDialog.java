package com.temuin.module.team.ui;

import com.temuin.module.competition.model.InfoLomba;
import com.temuin.module.team.service.TimException;
import com.temuin.module.team.service.TimService;
import com.temuin.shared.model.TimLomba;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TimFormDialog extends JDialog {

    private final TimService timService;
    private final int ketuaId;
    private final TimLomba timLama;
    private final List<InfoLomba> daftarLomba;

    private boolean berhasilDisimpan = false;

    private JTextField txtNamaTim;
    private JTextField txtNamaLomba;
    private JTextField txtJumlahAnggota;
    private JTextField txtTanggal;
    private JTextField txtGambar;
    private JTextField txtSkills;

    private JTextArea txtDeskripsi;

    private JComboBox<InfoLomba> cbLomba;
    private JComboBox<String> cbKategori;

    public TimFormDialog(
            Window owner,
            TimService timService,
            int ketuaId,
            TimLomba timLama,
            List<InfoLomba> daftarLomba) {

        super(
                owner,
                timLama == null ? "Buat Tim Baru" : "Edit Tim",
                ModalityType.APPLICATION_MODAL
        );

        this.timService = timService;
        this.ketuaId = ketuaId;
        this.timLama = timLama;
        this.daftarLomba = daftarLomba;

        buatKomponen();
        aturDialog();
    }

    public boolean tampilkan() {
        setVisible(true);
        return berhasilDisimpan;
    }

    private void aturDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(650, 620);
        setMinimumSize(new Dimension(550, 500));
        setLocationRelativeTo(getOwner());
    }

    // ================= MEMBUAT FORM =================

    private void buatKomponen() {

        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtNamaTim = new JTextField(
                nilaiAtauKosong(
                        timLama == null ? null : timLama.getNamaTim()
                ),
                24
        );

        txtNamaLomba = new JTextField(
                nilaiAtauKosong(
                        timLama == null ? null : timLama.getNamaLomba()
                ),
                24
        );

        cbLomba = new JComboBox<>();
        cbLomba.addItem(null);

        cbLomba.setRenderer(new DefaultListCellRenderer() {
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
                        cellHasFocus
                );

                if (value instanceof InfoLomba lomba) {
                    setText(lomba.getJudul());
                } else {
                    setText("-- Tidak dihubungkan --");
                }

                return this;
            }
        });

        muatPilihanLomba();

        cbLomba.addActionListener(e -> {
            InfoLomba pilihan =
                    (InfoLomba) cbLomba.getSelectedItem();

            if (pilihan != null) {
                txtNamaLomba.setText(pilihan.getJudul());
            }
        });

        cbKategori = new JComboBox<>(
                new String[]{"IT", "Non-IT"}
        );

        txtJumlahAnggota = new JTextField(
                timLama == null
                        ? "4"
                        : String.valueOf(timLama.getJumlahAnggota()),
                24
        );

        txtTanggal = new JTextField(
                timLama == null
                        ? LocalDate.now().plusDays(14).toString()
                        : String.valueOf(timLama.getTanggalPenutupan()),
                24
        );

        txtGambar = new JTextField(
                nilaiAtauKosong(
                        timLama == null ? null : timLama.getGambar()
                ),
                18
        );

        txtSkills = new JTextField(
                nilaiAtauKosong(
                        timLama == null
                                ? null
                                : timLama.getSkillsDibutuhkan()
                ),
                24
        );

        txtDeskripsi = new JTextArea(
                nilaiAtauKosong(
                        timLama == null ? null : timLama.getDeskripsi()
                ),
                4,
                24
        );

        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);

        if (timLama != null) {
            cbKategori.setSelectedItem(timLama.getKategori());
        }

        int row = 0;

        tambahBaris(form, g, row++, "Nama Tim *", txtNamaTim);
        tambahBaris(form, g, row++, "Pilih Kompetisi", cbLomba);
        tambahBaris(form, g, row++, "Nama Kompetisi *", txtNamaLomba);
        tambahBaris(form, g, row++, "Kategori *", cbKategori);
        tambahBaris(form, g, row++, "Jumlah Anggota *", txtJumlahAnggota);
        tambahBaris(form, g, row++, "Tanggal Penutupan *", txtTanggal);
        tambahBaris(form, g, row++, "Skill / Posisi *", txtSkills);

        JPanel gambarPanel = new JPanel(new BorderLayout(5, 0));
        gambarPanel.add(txtGambar, BorderLayout.CENTER);

        JButton btnPilihGambar = tombolBiasa("Pilih");
        btnPilihGambar.addActionListener(e -> pilihGambar());

        gambarPanel.add(btnPilihGambar, BorderLayout.EAST);

        tambahBaris(
                form,
                g,
                row++,
                "Gambar (opsional)",
                gambarPanel
        );

        tambahBaris(
                form,
                g,
                row,
                "Deskripsi",
                new JScrollPane(txtDeskripsi)
        );

        JLabel bantuan = new JLabel(
                "* Wajib diisi. Pisahkan skill/posisi dengan koma. "
                        + "Format tanggal: YYYY-MM-DD."
        );

        bantuan.setFont(new Font("SansSerif", Font.ITALIC, 11));
        bantuan.setForeground(new Color(100, 105, 120));

        JPanel isiForm = new JPanel(new BorderLayout(4, 4));
        isiForm.add(form, BorderLayout.CENTER);
        isiForm.add(bantuan, BorderLayout.SOUTH);

        utama.add(new JScrollPane(isiForm), BorderLayout.CENTER);
        utama.add(buatPanelTombol(), BorderLayout.SOUTH);

        setContentPane(utama);
    }

    // ================= PILIHAN LOMBA =================

    private void muatPilihanLomba() {

        for (InfoLomba lomba : daftarLomba) {

            cbLomba.addItem(lomba);

            if (timLama != null
                    && timLama.getLombaId() == lomba.getId()) {

                cbLomba.setSelectedItem(lomba);
            }
        }
    }

    // ================= TOMBOL =================

    private JPanel buatPanelTombol() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton btnBatal = tombolBiasa("Batal");
        JButton btnSimpan = tombolUtama("Simpan");

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanTim());

        panel.add(btnBatal);
        panel.add(btnSimpan);

        return panel;
    }

    private JButton tombolUtama(String teks) {

        JButton button = new JButton(teks);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(new Color(31, 45, 107));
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

    // ================= PILIH GAMBAR =================

    private void pilihGambar() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Pilih gambar tim");

        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Gambar JPG, JPEG, PNG, WEBP",
                        "jpg",
                        "jpeg",
                        "png",
                        "webp"
                )
        );

        if (chooser.showOpenDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            txtGambar.setText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        }
    }

    // ================= SIMPAN DATA =================

    private void simpanTim() {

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
                        "Lengkapi seluruh data wajib."
                );
            }

            int jumlahAnggota = Integer.parseInt(jumlahText);

            if (jumlahAnggota <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah anggota harus lebih dari 0."
                );
            }

            LocalDate tanggalPenutupan =
                    LocalDate.parse(tanggalText);

            TimLomba tim = timLama == null
                    ? new TimLomba()
                    : salinTimLama();

            tim.setKetuaId(ketuaId);
            tim.setNamaTim(namaTim);
            tim.setNamaLomba(namaLomba);

            InfoLomba lombaDipilih =
                    (InfoLomba) cbLomba.getSelectedItem();

            if (lombaDipilih != null) {
                tim.setLombaId(lombaDipilih.getId());
            } else if (timLama == null) {
                tim.setLombaId(0);
            }

            tim.setKategori(
                    (String) cbKategori.getSelectedItem()
            );

            tim.setJumlahAnggota(jumlahAnggota);
            tim.setTanggalPenutupan(tanggalPenutupan);
            tim.setGambar(kosongKeNull(txtGambar.getText()));
            tim.setSkillsDibutuhkan(skills);
            tim.setDeskripsi(kosongKeNull(txtDeskripsi.getText()));

            if (timLama == null) {

                int idBaru = timService.buatTim(tim);

                JOptionPane.showMessageDialog(
                        this,
                        "Tim berhasil dibuat dengan ID " + idBaru + ".",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                timService.editTim(tim);

                JOptionPane.showMessageDialog(
                        this,
                        "Data tim berhasil diperbarui.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            berhasilDisimpan = true;
            dispose();

        } catch (NumberFormatException ex) {

            tampilkanPeringatan(
                    "Jumlah anggota harus berupa angka."
            );

        } catch (DateTimeParseException ex) {

            tampilkanPeringatan(
                    "Format tanggal tidak valid. Gunakan YYYY-MM-DD."
            );

        } catch (IllegalArgumentException | TimException ex) {

            tampilkanPeringatan(ex.getMessage());
        }
    }

    // Membuat salinan agar data tabel tidak ikut berubah
    // jika proses edit gagal atau dibatalkan.
    private TimLomba salinTimLama() {

        TimLomba tim = new TimLomba();

        tim.setId(timLama.getId());
        tim.setKetuaId(timLama.getKetuaId());
        tim.setNamaKetua(timLama.getNamaKetua());
        tim.setLombaId(timLama.getLombaId());
        tim.setGambar(timLama.getGambar());
        tim.setNamaTim(timLama.getNamaTim());
        tim.setNamaLomba(timLama.getNamaLomba());
        tim.setKategori(timLama.getKategori());
        tim.setDeskripsi(timLama.getDeskripsi());
        tim.setSkillsDibutuhkan(timLama.getSkillsDibutuhkan());
        tim.setJumlahAnggota(timLama.getJumlahAnggota());
        tim.setJumlahDiterima(timLama.getJumlahDiterima());
        tim.setTanggalPenutupan(timLama.getTanggalPenutupan());
        tim.setAturanStatus(timLama.getAturanStatus());
        tim.setSudahDitinjau(timLama.isSudahDitinjau());
        tim.setDaftarRole(timLama.getDaftarRole());

        return tim;
    }

    // ================= HELPER =================

    private void tambahBaris(
            JPanel panel,
            GridBagConstraints g,
            int row,
            String label,
            Component input) {

        g.gridy = row;

        g.gridx = 0;
        g.weightx = 0.28;

        panel.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 0.72;

        panel.add(input, g);
    }

    private String nilaiAtauKosong(String nilai) {
        return nilai == null ? "" : nilai;
    }

    private String kosongKeNull(String nilai) {

        String hasil = nilai == null
                ? ""
                : nilai.trim();

        return hasil.isEmpty() ? null : hasil;
    }

    private void tampilkanPeringatan(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Periksa Data",
                JOptionPane.WARNING_MESSAGE
        );
    }
}


