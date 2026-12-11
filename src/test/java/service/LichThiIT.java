package service;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;
import model.TietHoc;

class LichThiIT extends CsdlThu {
    private final LichThiService thi = new LichThiService();
    private static final TietHoc TIET = new TietHoc(11, 12);

    @Test
    void dangKySauKhiXepThi() {
        ghi("UPDATE hoc_ky SET dk_mo_luc=NOW()-INTERVAL 1 DAY, dk_dong_luc=NOW()+INTERVAL 1 DAY WHERE id=3");
        LocalDate ngay = LocalDate.now().plusYears(3);
        thi.xep(2, 5, 1, ngay, TIET);
        thi.xep(2, 13, 2, ngay, TIET);
        var dk = new DangKyService();
        assertEquals("Trùng lịch thi", loi(() -> dk.dangKy(7, 13)));
        ghi("UPDATE phong_hoc SET suc_chua=1 WHERE id=2");
        thi.xep(2, 13, 2, ngay.plusDays(1), TIET);
        dk.dangKy(7, 13);
        assertEquals("Phòng thi hết chỗ", loi(() -> dk.dangKy(8, 13)));
    }

    @Test
    void lichHocMoiPhaiTranhBuoiThi() {
        LocalDate ngay = LocalDate.now().plusWeeks(3);
        ghi("UPDATE hoc_ky SET ngay_bat_dau=CURDATE()-INTERVAL 7 DAY, ngay_ket_thuc=CURDATE()+INTERVAL 60 DAY WHERE id=3");
        thi.xep(2, 9, 1, ngay, TIET);
        var lop = new LopHocPhanService();
        String thu = Integer.toString(ngay.getDayOfWeek().getValue() + 1);
        var cungPhong = new model.LichHocForm("1", thu, "11", "12");
        assertEquals("Trùng lịch phòng hoặc giảng viên", loi(() -> lop.themLich(2, 14, cungPhong)));
        var cungGv = new model.LichHocForm("2", thu, "11", "12");
        assertEquals("Trùng lịch phòng hoặc giảng viên", loi(() -> lop.themLich(2, 12, cungGv)));
    }

    @Test
    void xepDongThoiKhacKyCungSinhVien() throws Exception {
        LocalDate ngay = LocalDate.now().plusYears(3);
        var batDau = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var a = pool.submit(() -> {
                batDau.await();
                return loi(() -> thi.xep(2, 1, 1, ngay, TIET));
            });
            var b = pool.submit(() -> {
                batDau.await();
                return loi(() -> thi.xep(2, 6, 2, ngay, TIET));
            });
            batDau.countDown();
            var ketQua = List.of(a.get(12, TimeUnit.SECONDS), b.get(12, TimeUnit.SECONDS));
            assertTrue(ketQua.contains("Không có lỗi"));
            assertTrue(ketQua.contains("Trùng lịch thi của 6 sinh viên"));
            assertEquals("1", giaTri("SELECT COUNT(*) FROM lich_thi"));
        } finally {
            pool.shutdownNow();
        }
    }
}
