package web;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.junit.jupiter.api.Test;

class PhanCWebIT extends WebThu {
    private static LocalDate thuHai() {
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static String buoi(int lop, LocalDate ngay) {
        return "/diem-danh/buoi?lopHocPhanId=" + lop + "&ngay=" + ngay + "&tietBatDau=1";
    }

    @Test
    void diemDanhTheoLopVaNguongVang() {
        LocalDate dauKy = thuHai().minusWeeks(5);
        ghi("UPDATE hoc_ky SET ngay_bat_dau='" + dauKy + "', ngay_ket_thuc='" + dauKy.plusDays(34) + "' WHERE id=2");
        var gv = dangNhap("gv02");
        assertEquals(200, gv.mo("/diem-danh").ma());
        LocalDate thuBa = dauKy.plusDays(1);
        String url = buoi(6, thuBa);
        assertEquals(404, gv.gui(buoi(5, dauKy)).ma());
        assertEquals(404, gv.gui(url, "vang", "30").ma());
        assertEquals("0", giaTri("SELECT COUNT(*) FROM buoi_diem_danh"));
        assertEquals(200, gv.mo(url).ma());
        assertEquals(302, gv.gui(url, "vang", "31", "coPhep", "34").ma());
        var sv = dangNhap("sv01");
        var dungNguong = sv.mo("/xem-lich-thi");
        assertTrue(dungNguong.co("3/15 tiết"));
        assertFalse(dungNguong.co("Cấm thi"));
        assertEquals(302, gv.gui(buoi(6, thuBa.plusWeeks(1)), "vang", "31").ma());
        assertTrue(sv.mo("/xem-lich-thi").co("Cấm thi"));
        assertFalse(dangNhap("sv02").mo("/xem-lich-thi").co("Cấm thi"));
        assertEquals(302, gv.gui(url).ma());
        assertFalse(sv.mo("/xem-lich-thi").co("Cấm thi"));
        ghi("UPDATE lop_hoc_phan SET da_chot_diem=1 WHERE id=6");
        assertEquals(422, gv.gui(url, "vang", "31").ma());
    }

    @Test
    void nghiVaBu() {
        LocalDate nghi = thuHai().minusWeeks(1);
        LocalDate bu = nghi.plusDays(1);
        ghi("UPDATE hoc_ky SET ngay_bat_dau='" + nghi + "', ngay_ket_thuc='" + nghi.plusWeeks(3) + "' WHERE id=2");
        ghi("UPDATE bao_nghi SET ngay_nghi='" + nghi + "' WHERE id=1");
        ghi("UPDATE day_bu SET ngay_bu='" + bu + "', trang_thai='DA_DUYET' WHERE id=1");
        var gv = dangNhap("gv01");
        gv.mo("/diem-danh");
        assertEquals(422, gv.gui(buoi(5, nghi)).ma());
        assertEquals(422, gv.gui(buoi(5, thuHai().plusWeeks(1))).ma());
        assertEquals(302, gv.gui(buoi(5, bu), "vang", "30").ma());
    }

    @Test
    void thiVaThongBaoTheoLop() {
        var dt = dangNhap("daotao");
        assertEquals(200, dt.mo("/lich-thi").ma());
        LocalDate ngay = thuHai().plusWeeks(2).plusDays(6);
        ghi("UPDATE hoc_ky SET ngay_bat_dau=CURDATE()-INTERVAL 3 DAY, ngay_ket_thuc=CURDATE()+INTERVAL 60 DAY WHERE id=2");
        assertEquals(422, xep(dt, 5, 1, thuHai().plusWeeks(1), 1).ma());
        ghi("UPDATE day_bu SET ngay_bu='" + ngay + "', trang_thai='DA_DUYET' WHERE id=1");
        assertEquals(422, xep(dt, 5, 1, ngay, 1).ma());
        ghi("UPDATE day_bu SET trang_thai='TU_CHOI' WHERE id=1");
        ghi("UPDATE phong_hoc SET suc_chua=1 WHERE id=1");
        assertTrue(xep(dt, 5, 1, ngay, 1).co("Phòng không đủ chỗ"));
        assertEquals(302, xep(dt, 5, 2, ngay, 1).ma());
        assertEquals(422, xep(dt, 8, 2, ngay, 1).ma());
        assertTrue(xep(dt, 6, 3, ngay, 1).co("Trùng lịch thi của 6 sinh viên"));
        assertEquals("1", giaTri("SELECT COUNT(*) FROM lich_thi"));
        assertEquals(302, xep(dt, 5, 3, ngay, 4).ma());
        assertEquals("1", giaTri("SELECT COUNT(*) FROM lich_thi"));
        var gv = dangNhap("gv01");
        assertTrue(gv.mo("/xem-lich-thi").co("B201"));
        assertTrue(dangNhap("sv01").mo("/xem-lich-thi").co("B201"));
        assertFalse(dangNhap("sv06").mo("/xem-lich-thi").co("B201"));
        assertTrue(gv.mo("/thong-bao").co("Lịch thi CTDL.261.01"));
        assertEquals("7", giaTri("SELECT COUNT(*) FROM thong_bao_nhan WHERE thong_bao_id=(SELECT MAX(id) FROM thong_bao)"));
        ghi("UPDATE bao_nghi SET ngay_nghi='" + ngay.minusDays(6) + "' WHERE id=1");
        gv.mo("/bao-nghi");
        assertTrue(gv.gui("/bao-nghi/day-bu", "baoNghiId", "1", "phongId", "3", "ngay", ngay.toString(),
                "tietBatDau", "4", "tietKetThuc", "5").co("Trùng lịch phòng hoặc giảng viên"));
    }

    private static TrinhDuyet.TraLoi xep(TrinhDuyet dt, int lop, int phong, LocalDate ngay, int tiet) {
        return dt.gui("/lich-thi", "lopHocPhanId", String.valueOf(lop), "phongId", String.valueOf(phong),
                "ngay", ngay.toString(), "tietBatDau", String.valueOf(tiet), "tietKetThuc", String.valueOf(tiet+1));
    }

    @Test
    void nhatKyMenuVaThongKe() {
        var dt = dangNhap("daotao");
        assertEquals(403, dt.mo("/nhat-ky").ma());
        assertEquals(200, dt.mo("/phong").ma());
        assertEquals(302, dt.gui("/phong/them", "ma", "C999", "sucChua", "40").ma());
        var admin = dangNhap("admin");
        var nhatKy = admin.mo("/nhat-ky?taiKhoan=daotao&ngay=" + LocalDate.now());
        assertEquals(200, nhatKy.ma());
        assertTrue(nhatKy.co("phong_hoc"));
        assertFalse(admin.mo("/nhat-ky?taiKhoan=gv01").co("phong_hoc"));
        assertTrue(dt.mo("/trang-chu").co(">Duyệt nghỉ</a>"));
        ghi("DELETE FROM vai_tro_quyen WHERE vai_tro_id=2 AND quyen_id=6");
        var menu = dt.mo("/trang-chu");
        assertFalse(menu.co(">Duyệt nghỉ</a>"));
        assertTrue(menu.co(">Mở lớp</a>"));
        assertTrue(dt.mo("/thong-ke?hocKyId=2").co("Trống"));
        var thongKe = dt.mo("/thong-ke?hocKyId=1");
        assertTrue(thongKe.co("85.71%"));
        assertTrue(thongKe.co("Sinh viên: <strong>10</strong>"));
    }
}
