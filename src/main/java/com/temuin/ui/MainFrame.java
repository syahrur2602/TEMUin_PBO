package com.temuin.ui;
import com.temuin.module.competition.CompetitionModule;
import javax.swing.*;
import java.awt.*;

import com.temuin.module.supervision.ui.SupervisionFrame;

public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("TEMUin - Team Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JButton teamButton = new JButton("Manajemen Tim");
        JButton recruitmentButton = new JButton("Rekrutmen Anggota");
        JButton supervisionButton = new JButton("Pengajuan Dosen");
        JButton competitionButton = new JButton("Informasi Lomba");

        mainPanel.add(teamButton);
        mainPanel.add(recruitmentButton);
        mainPanel.add(supervisionButton);
        mainPanel.add(competitionButton);

        add(mainPanel, BorderLayout.CENTER);

        teamButton.addActionListener(e ->
                showModule("Manajemen Tim"));

        recruitmentButton.addActionListener(e ->
                showModule("Rekrutmen Anggota"));

        supervisionButton.addActionListener(e ->
                new SupervisionFrame().setVisible(true));

        competitionButton.addActionListener(e ->
                CompetitionModule.buka(this));
    }

    private void showModule(String moduleName) {
        JOptionPane.showMessageDialog(
                this,
                moduleName + " sedang dalam tahap pengembangan."
        );
    }
}