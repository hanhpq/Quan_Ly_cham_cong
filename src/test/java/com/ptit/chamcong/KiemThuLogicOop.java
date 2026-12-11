package com.ptit.chamcong;

import com.ptit.chamcong.model.*;
import com.ptit.chamcong.util.TinhCong;
import com.ptit.chamcong.util.KetQuaTinhCong;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị các lớp nghiệp vụ thuần Java (không cần CSDL / Spring): tính công,
 * đa hình, đóng gói, hệ số tăng ca, loại đơn nghỉ, quy tắc duyệt. Chạy bằng {@code mvn test}.
 */
class KiemThuLogicOop {

    /** Ca hành chính 08:00 - 17:00, nghỉ trưa 12:00 - 13:00 dùng chung cho các ca kiểm thử. */
    private final CaLamViec office = new CaLamViec("Hành chính", LocalTime.of(8, 0), LocalTime.of(17, 0),
            LocalTime.of(12, 0), LocalTime.of(13, 0));

    /** Đến 08:10 (trong 15 phút cho phép) vẫn đúng giờ; làm 470 phút (đã trừ 1 giờ nghỉ trưa). */
    @Test
    void denTrongPhutChoPhepKhongTinhTre() {
        KetQuaTinhCong r = TinhCong.tinh(office, LocalTime.of(8, 10), LocalTime.of(17, 5), 15);
        assertEquals(TrangThaiChamCong.DUNG_GIO, r.getTrangThai());
        assertEquals(470, r.getSoPhutLam());
    }

    /** Đi trễ, về sớm 30 phút, vừa trễ vừa về sớm. */
    @Test
    void treVaVeSom() {
        assertEquals(TrangThaiChamCong.DI_TRE,
                TinhCong.tinh(office, LocalTime.of(8, 20), LocalTime.of(17, 0), 15).getTrangThai());
        KetQuaTinhCong veSom = TinhCong.tinh(office, LocalTime.of(8, 0), LocalTime.of(16, 30), 15);
        assertEquals(TrangThaiChamCong.VE_SOM, veSom.getTrangThai());
        assertEquals(30, veSom.getSoPhutVeSom());
        assertEquals(TrangThaiChamCong.TRE_VA_VE_SOM,
                TinhCong.tinh(office, LocalTime.of(9, 0), LocalTime.of(16, 0), 15).getTrangThai());
    }

    /** Giờ làm chỉ tính trong khung ca, trừ nghỉ trưa; chưa check-out thì 0 phút. */
    @Test
    void gioLamChiTinhTrongCaVaTruNghiTrua() {
        assertEquals(480, TinhCong.tinh(office, LocalTime.of(8, 0), LocalTime.of(17, 5), 15).getSoPhutLam());
        assertEquals(0, TinhCong.tinh(office, LocalTime.of(8, 0), null, 15).getSoPhutLam());
    }

    /** Đa hình: cùng gọi getVaiTro() / phaiChamCong() nhưng mỗi lớp con trả kết quả riêng. */
    @Test
    void daHinhBaActor() {
        NguoiDung nhanVien = NhaMayNguoiDung.tao(VaiTro.NHAN_VIEN);
        NguoiDung quanLy = NhaMayNguoiDung.tao(VaiTro.QUAN_LY);
        NguoiDung quanTri = NhaMayNguoiDung.tao(VaiTro.QUAN_TRI);
        assertTrue(nhanVien.phaiChamCong());
        assertFalse(quanLy.phaiChamCong());
        assertFalse(quanTri.phaiChamCong());
        assertEquals(VaiTro.NHAN_VIEN, nhanVien.getVaiTro());
        assertEquals(VaiTro.QUAN_LY, quanLy.getVaiTro());
        assertEquals(VaiTro.QUAN_TRI, quanTri.getVaiTro());
    }

    /** Đóng gói: setter từ chối dữ liệu sai. */
    @Test
    void dongGoiChanDuLieuSai() {
        NguoiDung u = NhaMayNguoiDung.tao(VaiTro.NHAN_VIEN);
        assertThrows(IllegalArgumentException.class, () -> u.setHoTen("  "));
        assertThrows(IllegalArgumentException.class, () -> u.setEmail("khong-hop-le"));
        assertThrows(IllegalArgumentException.class, () -> new CauHinhHeThong().setHeSoTangCa(0.5));
    }

    /** 2 giờ tăng ca x hệ số mặc định 1,5 = 3 giờ quy đổi. */
    @Test
    void gioTangCaQuyDoiTheoHeSo() {
        DonTangCa don = new DonTangCa();
        don.setSoGio(2);
        don.setHeSo(new CauHinhHeThong().getHeSoTangCa());
        assertEquals(3.0, don.getGioQuyDoi());
    }

    /** Đa hình của đơn nghỉ: trừ phép / tính lương khác nhau theo loại. */
    @Test
    void cacLoaiDonNghiKhacNhauVeLuongVaPhep() {
        assertTrue(NhaMayDonNghi.tao(LoaiNghi.PHEP_NAM).truPhepNam());
        assertFalse(NhaMayDonNghi.tao(LoaiNghi.NGHI_OM).truPhepNam());
        assertTrue(NhaMayDonNghi.tao(LoaiNghi.NGHI_OM).isCoLuong());
        assertFalse(NhaMayDonNghi.tao(LoaiNghi.KHONG_LUONG).isCoLuong());
    }

    /** Quy tắc duyệt dùng chung: đơn đã xử lý, không đúng trưởng phòng, từ chối không lý do đều bị chặn. */
    @Test
    void quyTacDuyetChanTruongHopSai() {
        com.ptit.chamcong.service.QuyTacDuyet qt = new com.ptit.chamcong.service.QuyTacDuyet();
        NguoiDung ql = NhaMayNguoiDung.tao(VaiTro.QUAN_LY);
        ql.setId(1L);
        PhongBan pb = new PhongBan("CNTT", null);
        pb.setQuanLy(ql);
        NguoiDung nv = NhaMayNguoiDung.tao(VaiTro.NHAN_VIEN);
        nv.setId(2L);
        nv.setPhongBan(pb);
        NguoiDung nguoiKhac = NhaMayNguoiDung.tao(VaiTro.QUAN_LY);
        nguoiKhac.setId(3L);

        assertDoesNotThrow(() -> qt.kiemTraDuocDuyet(ql, nv, TrangThaiDon.CHO_DUYET, true, null));
        assertEquals("Đơn này đã được xử lý", assertThrows(com.ptit.chamcong.exception.LoiNghiepVu.class,
                () -> qt.kiemTraDuocDuyet(ql, nv, TrangThaiDon.DA_DUYET, true, null)).getMessage());
        assertEquals("Bạn không có quyền duyệt đơn này", assertThrows(com.ptit.chamcong.exception.LoiNghiepVu.class,
                () -> qt.kiemTraDuocDuyet(nguoiKhac, nv, TrangThaiDon.CHO_DUYET, true, null)).getMessage());
        assertEquals("Hãy nhập lý do từ chối", assertThrows(com.ptit.chamcong.exception.LoiNghiepVu.class,
                () -> qt.kiemTraDuocDuyet(ql, nv, TrangThaiDon.CHO_DUYET, false, "  ")).getMessage());
        assertNull(com.ptit.chamcong.service.QuyTacDuyet.chuanHoaGhiChu("   "));
        assertEquals("ok", com.ptit.chamcong.service.QuyTacDuyet.chuanHoaGhiChu(" ok "));
    }
}
