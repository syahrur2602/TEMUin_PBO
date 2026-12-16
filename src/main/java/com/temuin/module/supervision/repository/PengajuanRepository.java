
package com.temuin.module.supervision.repository;

import com.temuin.module.supervision.model.PengajuanBimbingan;
import java.util.ArrayList;

public interface PengajuanRepository {

    PengajuanBimbingan save(PengajuanBimbingan pengajuan);

    PengajuanBimbingan findById(int id);

    ArrayList<PengajuanBimbingan> findByDosenId(int dosenId);

    boolean updateStatus(PengajuanBimbingan pengajuan, int dosenId);
}
