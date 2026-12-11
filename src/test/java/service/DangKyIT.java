package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import util.KhongTimThayException;

class DangKyIT extends CsdlThu {
    private final DangKyService service = new DangKyService();

    @BeforeEach
    void moKyDangKy() {
        ghi("UPDATE hoc_ky SET dk_mo_luc = NOW() - INTERVAL 1 DAY, dk_dong_luc = NOW() + INTERVAL 1 DAY WHERE id = 3");
    }

    @Test
    void kiemTraCacDieuKienTheoThuTu() {
        assertEquals("Ngoài thời gian đăng ký", loi(() -> service.dangKy(16, 5)));
        assertEquals("Sinh viên không đang học", loi(() -> service.dangKy(16, 13)));
        assertEquals("Đã đăng ký học phần", loi(() -> service.dangKy(13, 10)));
        assertEquals("Chưa qua học phần trước", loi(() -> service.dangKy(12, 10)));

        ghi("UPDATE hoc_phan SET hoc_phan_truoc_id = NULL WHERE id = 7");
        service.dangKy(7, 9);
        assertEquals("Trùng lịch", loi(() -> service.dangKy(7, 11)));
        service.dangKy(7, 12);
        service.dangKy(7, 13);
        assertEquals("Quá tín chỉ", loi(() -> service.dangKy(7, 14)));
        assertEquals("Hết chỗ", loi(() -> service.dangKy(8, 9)));
    }

    @Test
    void haiSinhVienTranhChoCuoi() throws Exception {
        var sanSang = new CountDownLatch(2);
        var batDau = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var a = pool.submit(() -> dangKyCungLuc(7, sanSang, batDau));
            var b = pool.submit(() -> dangKyCungLuc(8, sanSang, batDau));
            try {
                if (!sanSang.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Chưa đủ hai lượt đăng ký");
                }
            } finally {
                batDau.countDown();
            }
            List<String> ketQua = List.of(a.get(12, TimeUnit.SECONDS), b.get(12, TimeUnit.SECONDS));
            assertEquals(1, ketQua.stream().filter("Hết chỗ"::equals).count());
            assertEquals(1, ketQua.stream().filter("Đã đăng ký"::equals).count());
            assertEquals("2", giaTri("SELECT COUNT(*) FROM dang_ky WHERE lop_hoc_phan_id = 9"));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void chiHuyDonCuaMinhTrongHanVaChuaCoDiem() {
        long dangKyId = service.dangKy(7, 13);
        assertThrows(KhongTimThayException.class, () -> service.huy(8, dangKyId));
        ghi("INSERT INTO diem (dang_ky_id, diem_qt) VALUES (" + dangKyId + ", 8)");
        assertEquals("Lớp đã có điểm", loi(() -> service.huy(7, dangKyId)));
        ghi("UPDATE hoc_ky SET dk_dong_luc = NOW() - INTERVAL 1 HOUR WHERE id = 3");
        assertEquals("Ngoài thời gian đăng ký", loi(() -> service.huy(7, dangKyId)));
        moKyDangKy();
        ghi("DELETE FROM diem WHERE dang_ky_id = " + dangKyId);
        service.huy(7, dangKyId);
        assertEquals("0", giaTri("SELECT COUNT(*) FROM dang_ky WHERE id = " + dangKyId));
    }

    private String dangKyCungLuc(long taiKhoanId, CountDownLatch sanSang, CountDownLatch batDau)
            throws InterruptedException {
        sanSang.countDown();
        if (!batDau.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Chưa bắt đầu đăng ký");
        }
        String ketQua = loi(() -> service.dangKy(taiKhoanId, 9));
        return ketQua.equals("Không có lỗi") ? "Đã đăng ký" : ketQua;
    }
}
