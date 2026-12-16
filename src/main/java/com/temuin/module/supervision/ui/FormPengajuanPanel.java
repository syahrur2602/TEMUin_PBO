
package com.temuin.module.supervision.ui;

import javax.swing.*;
import java.awt.*;
import com.temuin.module.supervision.service.PengajuanService;
import com.temuin.module.supervision.model.PengajuanBimbingan;

public class FormPengajuanPanel extends JPanel {

    private JTextField timIdField;
    private JTextField dosenIdField;
    private JTextArea proposalArea;
    private JButton submitButton;
    private PengajuanService service;

    public FormPengajuanPanel(PengajuanService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Form Pengajuan Bimbingan");
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel formPanel = new JPanel(new BorderLayout(10, 15));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        timIdField = new JTextField();
        dosenIdField = new JTextField();

        inputPanel.add(new JLabel("ID Tim:"));
        inputPanel.add(timIdField);

        inputPanel.add(new JLabel("ID Dosen:"));
        inputPanel.add(dosenIdField);

        proposalArea = new JTextArea(8, 20);
        proposalArea.setLineWrap(true);
        proposalArea.setWrapStyleWord(true);

        JPanel proposalPanel = new JPanel(new BorderLayout(5, 5));
        proposalPanel.add(new JLabel("Proposal:"), BorderLayout.NORTH);
        proposalPanel.add(new JScrollPane(proposalArea), BorderLayout.CENTER);

        formPanel.add(inputPanel, BorderLayout.NORTH);
        formPanel.add(proposalPanel, BorderLayout.CENTER);

        submitButton = new JButton("Ajukan Bimbingan");

        add(title, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(submitButton, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> ajukan());
    }

    
    private void ajukan() {

        try {
            int timId = Integer.parseInt(timIdField.getText().trim());
            int dosenId = Integer.parseInt(dosenIdField.getText().trim());

            String proposal = proposalArea.getText().trim();

            PengajuanBimbingan pengajuan =
                    service.ajukanBimbingan(timId, dosenId, proposal);

            JOptionPane.showMessageDialog(
                this,
                "Pengajuan berhasil disimpan!\nID Pengajuan: "
                        + pengajuan.getId()
            );

            timIdField.setText("");
            dosenIdField.setText("");
            proposalArea.setText("");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "ID Tim dan ID Dosen harus berupa angka."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengajukan bimbingan: " + e.getMessage()
            );
        }
    }

}
