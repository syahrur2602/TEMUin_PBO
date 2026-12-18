
package com.temuin.module.team.repository;

import com.temuin.module.team.model.MahasiswaOption;
import java.sql.SQLException;
import java.util.List;

public interface MahasiswaRepository {

    List<MahasiswaOption> findAll() throws SQLException;

}
