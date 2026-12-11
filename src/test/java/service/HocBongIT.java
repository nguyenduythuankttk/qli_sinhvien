package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import model.DonHocBong;
import model.HocBongForm;
import model.HocBongMo;
import util.KhongCoQuyenException;
import util.KhongTimThayException;

class HocBongIT extends CsdlThu {

    private static final long DAO_TAO = 2;
    private static final long SV01 = 7;
    private static final long SV07 = 13;
    private static final long SV08 = 14;
    private static final long SV10 = 16;
    private static final long KHUYEN_KHICH = 1;
    private static final long TAI_NANG = 2;

    private final HocBongService service = new HocBongService();

    @BeforeEach
    void conHan() {
        ghi("UPDATE hoc_bong SET han_nop = NOW() + INTERVAL 30 DAY");
    }

    @Test
    void donXepTheoGpaThang4RoiThang10() {
        assertEquals(List.of("SV001", "SV002", "SV003", "SV004"),
                service.don(DAO_TAO, KHUYEN_KHICH).stream().map(DonHocBong::maSv).toList());
    }

    @Test
    void nopDonChupLaiGpaCuaChinhMinh() {
        service.nop(SV08, TAI_NANG);

        assertEquals("8-3.63-8.38-CHO_DUYET", giaTri("SELECT CONCAT_WS('-', sinh_vien_id, gpa4_luc_nop, gpa10_luc_nop, "
                + "trang_thai) FROM don_hoc_bong WHERE hoc_bong_id = 2"));
        assertEquals("Đã nộp", loi(() -> service.nop(SV08, TAI_NANG)));
    }

    @Test
    void khongDuDieuKienThiKhongNopDuoc() {
        assertEquals("GPA chưa đủ", loi(() -> service.nop(SV07, TAI_NANG)));
        assertEquals("Không đang học", loi(() -> service.nop(SV10, TAI_NANG)));
        ghi("UPDATE hoc_bong SET han_nop = NOW() - INTERVAL 1 DAY");
        assertEquals("Hết hạn", loi(() -> service.nop(SV08, TAI_NANG)));
        assertThrows(KhongTimThayException.class, () -> service.nop(SV08, 99));
        assertThrows(KhongCoQuyenException.class, () -> service.nop(DAO_TAO, TAI_NANG));
        assertEquals("4", giaTri("SELECT COUNT(*) FROM don_hoc_bong"));
    }

    @Test
    void sinhVienThayTrangThaiCuaMinh() {
        List<HocBongMo> cuaSv01 = service.choSinhVien(SV01);

        HocBongMo daNop = cuaSv01.stream().filter(h -> h.hocBong().id() == KHUYEN_KHICH).findFirst().orElseThrow();
        HocBongMo chuaNop = cuaSv01.stream().filter(h -> h.hocBong().id() == TAI_NANG).findFirst().orElseThrow();
        assertEquals("CHO_DUYET", daNop.trangThai());
        assertTrue(chuaNop.nopDuoc());
        assertEquals("GPA chưa đủ", service.choSinhVien(SV07).get(0).lyDo());
    }

    @Test
    void duyetThiBaoDungSinhVien() {
        long hocBongId = service.duyet(DAO_TAO, donCua(1), true);

        assertEquals(KHUYEN_KHICH, hocBongId);
        assertEquals("DAT-2", giaTri("SELECT CONCAT_WS('-', trang_thai, nguoi_duyet_id) FROM don_hoc_bong WHERE sinh_vien_id = 1"));
        assertEquals("3", giaTri("SELECT COUNT(*) FROM don_hoc_bong WHERE trang_thai = 'CHO_DUYET'"));
        assertEquals("7", giaTri("SELECT GROUP_CONCAT(tai_khoan_id) FROM thong_bao_nhan n "
                + "JOIN thong_bao t ON t.id = n.thong_bao_id WHERE t.tieu_de = 'Học bổng'"));
        assertEquals("Đã xử lý", loi(() -> service.duyet(DAO_TAO, donCua(1), false)));
    }

    @Test
    void khongDuyetVuotSuat() {
        service.duyet(DAO_TAO, donCua(1), true);
        service.duyet(DAO_TAO, donCua(2), true);

        assertEquals("Hết suất", loi(() -> service.duyet(DAO_TAO, donCua(3), true)));
        service.duyet(DAO_TAO, donCua(3), false);

        assertEquals("2", giaTri("SELECT COUNT(*) FROM don_hoc_bong WHERE trang_thai = 'DAT'"));
    }

    @Test
    void haiNguoiCungDuyetSuatCuoiThiChiMotNguoiDuoc() throws Exception {
        service.duyet(DAO_TAO, donCua(1), true);
        long[] don = {donCua(2), donCua(3), donCua(4)};
        CountDownLatch xuatPhat = new CountDownLatch(1);
        ExecutorService luong = Executors.newFixedThreadPool(don.length);
        List<Future<String>> ketQua = new ArrayList<>();
        for (long donId : don) {
            ketQua.add(luong.submit(() -> {
                xuatPhat.await();
                return loi(() -> service.duyet(DAO_TAO, donId, true));
            }));
        }
        xuatPhat.countDown();
        List<String> loi = new ArrayList<>();
        for (Future<String> kq : ketQua) {
            loi.add(kq.get());
        }
        luong.shutdown();

        assertEquals(1, loi.stream().filter("Không có lỗi"::equals).count(), loi.toString());
        assertEquals(2, loi.stream().filter("Hết suất"::equals).count(), loi.toString());
        assertEquals("2", giaTri("SELECT COUNT(*) FROM don_hoc_bong WHERE trang_thai = 'DAT'"));
    }

    @Test
    void themSuaXoaHocBong() {
        long id = service.them(DAO_TAO, form("Vượt khó", "1", "3", "2.5"));
        service.capNhat(DAO_TAO, id, form("Vượt khó", "1", "5", "2"));

        assertEquals(5, service.lay(DAO_TAO, id).soSuat());
        assertEquals("23:59:59", giaTri("SELECT TIME(han_nop) FROM hoc_bong WHERE id = " + id));
        service.xoa(DAO_TAO, id);
        assertThrows(KhongTimThayException.class, () -> service.lay(DAO_TAO, id));
        assertEquals("Đang được dùng", loi(() -> service.xoa(DAO_TAO, KHUYEN_KHICH)));
        assertEquals("Sai số suất", loi(() -> service.them(DAO_TAO, form("X", "1", "0", "3"))));
        assertEquals("Sai GPA", loi(() -> service.them(DAO_TAO, form("X", "1", "1", "4.5"))));
    }

    @Test
    void daCoDonThiChiSuaDuocSuatVaHan() {
        service.duyet(DAO_TAO, donCua(1), true);
        service.duyet(DAO_TAO, donCua(2), true);

        assertEquals("Đã có đơn nộp", loi(() -> service.capNhat(DAO_TAO, KHUYEN_KHICH, form("Khuyến khích", "1", "2", "2"))));
        assertEquals("Ít hơn số đã duyệt", loi(() -> service.capNhat(DAO_TAO, KHUYEN_KHICH, form("Khuyến khích", "1", "1", "3"))));
        service.capNhat(DAO_TAO, KHUYEN_KHICH, form("Khuyến khích", "1", "4", "3.00"));

        assertEquals(4, service.lay(DAO_TAO, KHUYEN_KHICH).soSuat());
    }

    @Test
    void sinhVienKhongQuanLyDuocHocBong() {
        assertThrows(KhongCoQuyenException.class, () -> service.don(SV01, KHUYEN_KHICH));
        assertThrows(KhongCoQuyenException.class, () -> service.duyet(SV01, donCua(1), true));
        assertThrows(KhongTimThayException.class, () -> service.duyet(DAO_TAO, 999, true));
    }

    private static long donCua(long sinhVienId) {
        return Long.parseLong(giaTri("SELECT id FROM don_hoc_bong WHERE sinh_vien_id = " + sinhVienId));
    }

    private static HocBongForm form(String ten, String hocKyId, String soSuat, String gpa) {
        return new HocBongForm(ten, hocKyId, "5000000", soSuat, gpa, "8", LocalDate.now().plusDays(20).toString());
    }
}
