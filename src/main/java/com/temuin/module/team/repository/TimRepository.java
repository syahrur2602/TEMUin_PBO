package com.temuin.module.team.repository;

import com.temuin.shared.model.TimLomba;
import java.sql.SQLException;
import java.util.List;

public interface TimRepository {
    int save(TimLomba tim) throws SQLException;

    boolean punyaTimAktif(int ketuaId) throws SQLException;

    TimLomba findById(int id) throws SQLException;

    List<TimLomba> findByKetua(int ketuaId) throws SQLException;

    void update(TimLomba tim) throws SQLException;

    void close(int timId) throws SQLException;

    int countAnggotaDiterima(int timId) throws SQLException;
}
