package com.temuin.ui;

import com.temuin.module.competition.CompetitionModule;
import com.temuin.module.competition.repository.JdbcLombaRepository;

import javax.swing.*;
import java.awt.*;

import com.temuin.module.team.repository.JdbcMahasiswaRepository;
import com.temuin.module.team.repository.JdbcTimRepository;
import com.temuin.module.team.service.TimService;
import com.temuin.module.team.ui.TeamPanel;
import com.temuin.module.supervision.ui.SupervisionFrame;
import com.temuin.module.recruitment.ui.RecruitmentPanel;

public class MainFrame extends JFrame {

        public MainFrame() {

                setTitle("TEMUin - Team Management System");
                setSize(900, 600);
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);

                JPanel mainPanel = new JPanel(new GridLayout(2, 2, 15, 15));
                mainPanel.setBorder(
                                BorderFactory.createEmptyBorder(30, 30, 30, 30));

                JButton teamButton = new JButton("Manajemen Tim");
                JButton recruitmentButton = new JButton("Rekrutmen Anggota");
                JButton supervisionButton = new JButton("Pengajuan Dosen");
                JButton competitionButton = new JButton("Informasi Lomba");

                mainPanel.add(teamButton);
                mainPanel.add(recruitmentButton);
                mainPanel.add(supervisionButton);
                mainPanel.add(competitionButton);

                add(mainPanel, BorderLayout.CENTER);

                // teamButton.addActionListener(e -> showModule("Manajemen Tim"));// COBA GANTI
                // DULU
                teamButton.addActionListener(e -> {
                        JFrame teamFrame = new JFrame("TEMUin - Manajemen Tim");
                        teamFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        teamFrame.setSize(1000, 650);
                        teamFrame.setLocationRelativeTo(this);

                      TeamPanel teamPanel = new TeamPanel(
        new TimService(new JdbcTimRepository()),
        new JdbcMahasiswaRepository(),
        new JdbcLombaRepository()
);
                        teamFrame.add(teamPanel);

                        teamFrame.setVisible(true);
                }); // ini bagian tim

                recruitmentButton.addActionListener(e -> {
                        JFrame recruitmentFrame = new JFrame("TEMUin - Rekrutmen & Lamaran Anggota");
                        recruitmentFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        recruitmentFrame.setSize(900, 580);
                        recruitmentFrame.setLocationRelativeTo(this);
                        recruitmentFrame.add(new RecruitmentPanel());
                        recruitmentFrame.setVisible(true);
                });

                supervisionButton.addActionListener(e -> new SupervisionFrame().setVisible(true));

                competitionButton.addActionListener(e -> CompetitionModule.buka(this));
        }

        private void showModule(String moduleName) {
                JOptionPane.showMessageDialog(
                                this,
                                moduleName + " sedang dalam tahap pengembangan.");
        }
}