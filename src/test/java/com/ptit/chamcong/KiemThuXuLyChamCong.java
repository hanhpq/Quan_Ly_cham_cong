package com.ptit.chamcong;

import com.ptit.chamcong.dto.*;
import com.ptit.chamcong.model.*;
import com.ptit.chamcong.repository.*;
import com.ptit.chamcong.service.*;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử tầng service chấm công / báo cáo bằng Mockito (giả lập các kho dữ liệu, không cần SQL Server).
 * <p>Dữ liệu tháng 10/2026: 8 ngày chấm công (đúng giờ, trễ, về sớm, làm cuối tuần, đã điều chỉnh),
 * 1 ngày lễ, đơn phép năm 2 ngày, nghỉ ốm 1 ngày, nghỉ không lương 1 ngày, 2 đơn tăng ca 2,5 giờ hệ số 1,5.
 */
class KiemThuXuLyChamCong {
    /**
     * getBanGhiNgay (đã tối ưu: chỉ dựng lịch 1 ngày) phải trả về đúng dòng tương ứng của getBanGhiThang,
     * và bảng tổng hợp tháng phải đúng các con số mong đợi.
     */
    @Test
    void lichNgayKhopLichThangVaTongHopDung() {
        CaLamViec ca = new CaLamViec("HC", LocalTime.of(8,0), LocalTime.of(17,0), LocalTime.of(12,0), LocalTime.of(13,0));
        PhongBan pb = new PhongBan("CNTT", "");
        NguoiDung ql = NhaMayNguoiDung.tao(VaiTro.QUAN_LY); ql.setId(1L); ql.setHoTen("QL");
        pb.setQuanLy(ql);
        NguoiDung nv = NhaMayNguoiDung.tao(VaiTro.NHAN_VIEN); nv.setId(2L); nv.setHoTen("NV"); nv.setCaLamViec(ca); nv.setPhongBan(pb);
        nv.setNgayVaoLam(LocalDate.of(2026,10,3));

        List<ChamCong> dsCC = new ArrayList<>();
        int[][] gio = {{6,8,0,17,0},{7,8,20,17,0},{8,8,0,16,30},{9,9,0,16,0},{11,8,5,17,10},{14,8,0,17,0},{20,7,50,18,0},{21,8,30,17,0}};
        for (int[] g : gio) {
            ChamCong c = new ChamCong(nv, LocalDate.of(2026,10,g[0]));
            c.setChamVao(LocalTime.of(g[1],g[2])); c.setChamRa(LocalTime.of(g[3],g[4]));
            c.apDungKetQua(com.ptit.chamcong.util.TinhCong.tinh(ca, c.getChamVao(), c.getChamRa(), 15));
            if (g[0]==21) c.setDaDieuChinh(true);
            if (g[0]==11) c.setDaDieuChinh(true);
            dsCC.add(c);
        }
        KhoChamCong khoCC = mock(KhoChamCong.class);
        when(khoCC.findByNguoiDungAndNgayLamBetween(any(), any(), any())).thenAnswer(i -> {
            LocalDate a = i.getArgument(1), b = i.getArgument(2);
            return dsCC.stream().filter(c -> !c.getNgayLam().isBefore(a) && !c.getNgayLam().isAfter(b)).toList();
        });
        when(khoCC.findByNguoiDungAndNgayLam(any(), any())).thenAnswer(i -> dsCC.stream().filter(c -> c.getNgayLam().equals(i.getArgument(1))).findFirst());

        List<DonNghi> dsDon = new ArrayList<>();
        DonNghi d1 = NhaMayDonNghi.tao(LoaiNghi.PHEP_NAM); d1.setNgayBatDau(LocalDate.of(2026,10,15)); d1.setNgayKetThuc(LocalDate.of(2026,10,16)); d1.setTrangThai(TrangThaiDon.DA_DUYET); d1.setNguoiDung(nv); d1.setSoNgay(2);
        DonNghi d2 = NhaMayDonNghi.tao(LoaiNghi.NGHI_OM); d2.setNgayBatDau(LocalDate.of(2026,10,22)); d2.setNgayKetThuc(LocalDate.of(2026,10,22)); d2.setTrangThai(TrangThaiDon.DA_DUYET); d2.setNguoiDung(nv);
        DonNghi d3 = NhaMayDonNghi.tao(LoaiNghi.KHONG_LUONG); d3.setNgayBatDau(LocalDate.of(2026,10,23)); d3.setNgayKetThuc(LocalDate.of(2026,10,23)); d3.setTrangThai(TrangThaiDon.DA_DUYET); d3.setNguoiDung(nv);
        dsDon.addAll(List.of(d1,d2,d3));
        KhoDonNghi khoDN = mock(KhoDonNghi.class);
        when(khoDN.timDonTrungNgay(anyLong(), any(), any(), any())).thenAnswer(i -> {
            Collection<TrangThaiDon> st = i.getArgument(1); LocalDate a = i.getArgument(2), b = i.getArgument(3);
            return dsDon.stream().filter(x -> st.contains(x.getTrangThai()) && !x.getNgayBatDau().isAfter(b) && !x.getNgayKetThuc().isBefore(a)).toList();
        });
        KhoNgayLe khoNL = mock(KhoNgayLe.class);
        NgayLe le = new NgayLe(LocalDate.of(2026,10,13), "Le test");
        when(khoNL.findByNgayBetween(any(), any())).thenAnswer(i -> {
            LocalDate a = i.getArgument(0), b = i.getArgument(1);
            return (!le.getNgay().isBefore(a) && !le.getNgay().isAfter(b)) ? List.of(le) : List.of();
        });
        KhoCauHinhHeThong khoCH = mock(KhoCauHinhHeThong.class);
        when(khoCH.findById(1L)).thenReturn(Optional.of(new CauHinhHeThong()));
        KhoDonTangCa khoTC = mock(KhoDonTangCa.class);
        DonTangCa tc = new DonTangCa(); tc.setSoGio(2.5); tc.setHeSo(1.5);
        when(khoTC.findByNguoiDungAndTrangThaiAndNgayLamBetween(any(), any(), any(), any())).thenReturn(List.of(tc, tc));
        KhoNguoiDung khoND = mock(KhoNguoiDung.class);

        XuLyNgayLe xlNL = new XuLyNgayLe(khoNL);
        LichLamViec lich = new LichLamViec(xlNL);
        XuLyCauHinh xlCH = new XuLyCauHinh(khoCH);
        QuyTacDuyet qt = new QuyTacDuyet();
        XuLyChamCong xl = new XuLyChamCong(khoCC, khoND, khoDN, xlNL, lich, xlCH, qt);
        XuLyBaoCao bc = new XuLyBaoCao(xl, khoTC);

        YearMonth ym = YearMonth.of(2026, 10);
        List<BanGhiNgay> thang = xl.getBanGhiThang(nv, ym);
        assertEquals(31, thang.size());
        for (BanGhiNgay r : thang) {
            BanGhiNgay n = xl.getBanGhiNgay(nv, r.getNgay());
            assertEquals(r.getTrangThai(), n.getTrangThai(), r.getNgay().toString());
            assertEquals(r.getGhiChu(), n.getGhiChu());
            assertEquals(r.isNgayLamViec(), n.isNgayLamViec());
            assertEquals(r.getLoaiNghi(), n.getLoaiNghi());
        }
        assertEquals(TrangThaiChamCong.NGAY_LE, xl.getBanGhiNgay(nv, LocalDate.of(2026, 10, 13)).getTrangThai());
        assertEquals(TrangThaiChamCong.VANG, xl.getBanGhiNgay(nv, LocalDate.of(2026, 10, 5)).getTrangThai());
        assertEquals(TrangThaiChamCong.CHUA_CHAM, xl.getBanGhiNgay(nv, LocalDate.of(2026, 10, 2)).getTrangThai()); // truoc ngay vao lam
        assertEquals("Làm cuối tuần, đã điều chỉnh", xl.getBanGhiNgay(nv, LocalDate.of(2026, 10, 11)).getGhiChu());

        TongHopThang t = bc.tongHop(nv, ym);
        assertEquals(21, t.getSoNgayCongChuan());
        assertEquals(8, t.getSoNgayDiLam());
        assertEquals(3, t.getSoLanTre());
        assertEquals(110, t.getSoPhutTre());
        assertEquals(2, t.getSoLanVeSom());
        assertEquals(8, t.getSoNgayVang());
        assertEquals(2, t.getSoNgayPhepNam());
        assertEquals(1, t.getSoNgayNghiOm());
        assertEquals(1, t.getSoNgayNghiKhongLuong());
        assertEquals(11.0, t.getTongCong());
        assertEquals(5.0, t.getSoGioTangCa());
        assertEquals(7.5, t.getSoGioTangCaQuyDoi());

        ThongKeCongTy k = bc.thongKe(List.of(nv, ql), ym);
        assertEquals(1, k.getDsNhanVien());
        assertEquals("CNTT", k.getDsPhongBan().get(0).getTen());
        assertTrue(qt.laTruongPhongCua(ql, nv));
        assertFalse(qt.laTruongPhongCua(nv, ql));
    }
}
