package com.ptit.chamcong.util;

import com.ptit.chamcong.model.TrangThaiChamCong;

/** Đối tượng bất biến chứa kết quả tính công của một lượt chấm công (do {@link TinhCong} trả về). */
public class KetQuaTinhCong {
    private final TrangThaiChamCong trangThai;
    private final int soPhutTre;
    private final int soPhutVeSom;
    private final int soPhutLam;

    /**
     * @param trangThai   trạng thái chấm công
     * @param soPhutTre   số phút đi trễ
     * @param soPhutVeSom số phút về sớm
     * @param soPhutLam   số phút làm việc trong ca
     */
    public KetQuaTinhCong(TrangThaiChamCong trangThai, int soPhutTre, int soPhutVeSom, int soPhutLam) {
        this.trangThai = trangThai;
        this.soPhutTre = soPhutTre;
        this.soPhutVeSom = soPhutVeSom;
        this.soPhutLam = soPhutLam;
    }

    // ----- Getter -----
    public TrangThaiChamCong getTrangThai() { return trangThai; }
    public int getSoPhutTre() { return soPhutTre; }
    public int getSoPhutVeSom() { return soPhutVeSom; }
    public int getSoPhutLam() { return soPhutLam; }
}
