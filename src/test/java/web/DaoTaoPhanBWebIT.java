package web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import org.junit.jupiter.api.Test;

class DaoTaoPhanBWebIT extends WebThu {
    @Test
    void danhMucTuMoLopDenXepLich() {
        TrinhDuyet dt = dangNhap("daotao");
        for (String trang : new String[]{"/hoc-phan", "/hoc-phan/them", "/hoc-phan/sua?hocPhanId=2", "/phong",
                "/hoc-ky", "/hoc-ky/sua?hocKyId=3", "/lop-hoc-phan", "/lop-hoc-phan/them"}) {
            assertEquals(200, dt.mo(trang).ma(), trang);
        }
        assertEquals(302, dt.gui("/phong/them", "ma", "C201", "sucChua", "25").ma());
        assertTrue(dt.mo("/phong?q=C201").co("C201"));
        assertEquals(422, dt.gui("/hoc-phan/sua", "hocPhanId", "1", "ma", "LTCB", "ten", "Lập trình",
                "soTinChi", "3", "khoaId", "1", "hocPhanTruocId", "2").ma());

        var taoLop = dt.gui("/lop-hoc-phan/them", "ma", "WEB.262.99", "hocPhanId", "4", "hocKyId", "3",
                "giangVienId", "1", "siSoToiDa", "10");
        assertEquals(302, taoLop.ma());
        assertEquals(200, dt.mo(taoLop.chuyenToi()).ma());
        String lopId = giaTri("SELECT id FROM lop_hoc_phan WHERE ma = 'WEB.262.99'");
        var trung = dt.gui("/lop-hoc-phan/lich/them", "lopHocPhanId", lopId, "phongId", "2",
                "thu", "2", "tietBatDau", "2", "tietKetThuc", "3");
        assertEquals(422, trung.ma());
        assertTrue(trung.co("Trùng lịch phòng hoặc giảng viên"));
        assertEquals(302, dt.gui("/lop-hoc-phan/lich/them", "lopHocPhanId", lopId, "phongId", "2",
                "thu", "2", "tietBatDau", "4", "tietKetThuc", "5").ma());
    }

    @Test
    void dangKyLaySinhVienTuPhienVaKetQuaHienTrenLich() {
        ghi("UPDATE hoc_ky SET dk_mo_luc = NOW() - INTERVAL 1 DAY, dk_dong_luc = NOW() + INTERVAL 1 DAY WHERE id = 3");
        TrinhDuyet sv = dangNhap("sv01");
        assertEquals(200, sv.mo("/dang-ky?hocKyId=3").ma());
        assertEquals(403, sv.guiVoiCsrf("", "/dang-ky/them", "lopHocPhanId", "9").ma());
        assertEquals(302, sv.gui("/dang-ky/them", "lopHocPhanId", "9", "sinhVienId", "2").ma());
        assertEquals("1", giaTri("SELECT sinh_vien_id FROM dang_ky WHERE lop_hoc_phan_id = 9 AND sinh_vien_id <> 7"));
        assertTrue(sv.mo("/lich?ngay=2027-02-22").co("WEB.262.01"));
        assertFalse(dangNhap("sv02").mo("/lich?ngay=2027-02-22").co("WEB.262.01"));
    }

    @Test
    void baoNghiVaDayBuCapNhatLichVaThongBaoDungLop() {
        LocalDate thuHai = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        String ngayNghi = thuHai.toString();
        String ngayBu = thuHai.plusDays(1).toString();
        ghi("UPDATE hoc_ky SET ngay_bat_dau = CURDATE() - INTERVAL 1 DAY, "
                + "ngay_ket_thuc = CURDATE() + INTERVAL 14 DAY WHERE id = 2");

        TrinhDuyet gv = dangNhap("gv01");
        assertEquals(200, gv.mo("/bao-nghi/them?lichHocId=5&ngay=" + ngayNghi).ma());
        assertEquals(302, gv.gui("/bao-nghi/them", "lichHocId", "5", "ngay", ngayNghi, "lyDo", "Họp khoa").ma());
        String baoNghiId = giaTri("SELECT MAX(id) FROM bao_nghi");
        TrinhDuyet gvKhac = dangNhap("gv02");
        gvKhac.mo("/bao-nghi");
        assertEquals(404, gvKhac.gui("/bao-nghi/huy", "baoNghiId", baoNghiId).ma());
        assertEquals("CHO_DUYET", giaTri("SELECT trang_thai FROM bao_nghi WHERE id = " + baoNghiId));

        TrinhDuyet dt = dangNhap("daotao");
        assertEquals(200, dt.mo("/duyet-nghi").ma());
        assertEquals(200, dt.mo("/duyet-nghi/chi-tiet?baoNghiId=" + baoNghiId).ma());
        assertEquals(302, dt.gui("/duyet-nghi/nghi", "baoNghiId", baoNghiId, "quyetDinh", "duyet").ma());

        TrinhDuyet sv = dangNhap("sv01");
        assertTrue(sv.mo("/lich?ngay=" + ngayNghi).co(">Nghỉ</span>"));
        assertTrue(sv.mo("/thong-bao").co("Nghỉ học"));
        assertEquals("6", giaTri("SELECT COUNT(*) FROM thong_bao_nhan WHERE thong_bao_id = (SELECT MAX(id) FROM thong_bao)"));
        String thongBaoId = giaTri("SELECT MAX(id) FROM thong_bao");
        assertEquals(404, dangNhap("sv06").mo("/thong-bao/chi-tiet?thongBaoId=" + thongBaoId).ma());
        assertEquals(200, sv.mo("/thong-bao/chi-tiet?thongBaoId=" + thongBaoId).ma());
        assertEquals(302, sv.gui("/thong-bao/doc", "thongBaoId", thongBaoId).ma());
        assertEquals("1", giaTri("SELECT COUNT(*) FROM thong_bao_nhan WHERE doc_luc IS NOT NULL AND thong_bao_id = " + thongBaoId));

        assertEquals(200, gv.mo("/bao-nghi/day-bu?baoNghiId=" + baoNghiId).ma());
        var trungPhong = gv.gui("/bao-nghi/day-bu", "baoNghiId", baoNghiId, "ngay", ngayBu,
                "phongId", "2", "tietBatDau", "1", "tietKetThuc", "2");
        assertEquals(422, trungPhong.ma());
        assertTrue(trungPhong.co("Trùng lịch phòng hoặc giảng viên"));
        assertEquals(302, gv.gui("/bao-nghi/day-bu", "baoNghiId", baoNghiId, "ngay", ngayBu,
                "phongId", "3", "tietBatDau", "1", "tietKetThuc", "2").ma());
        String dayBuId = giaTri("SELECT id FROM day_bu WHERE bao_nghi_id = " + baoNghiId);
        assertTrue(dt.mo("/duyet-nghi/chi-tiet?baoNghiId=" + baoNghiId).co("Sinh viên trùng</dt><dd>6"));
        assertEquals(422, dt.gui("/duyet-nghi/day-bu", "baoNghiId", baoNghiId, "dayBuId", dayBuId,
                "quyetDinh", "duyet").ma());
        assertEquals(302, dt.gui("/duyet-nghi/day-bu", "baoNghiId", baoNghiId, "dayBuId", dayBuId,
                "quyetDinh", "duyet", "chapNhanTrung", "co").ma());
        assertTrue(sv.mo("/lich?ngay=" + ngayBu).co(">Học bù</span>"));
        assertTrue(sv.mo("/thong-bao").co("Học bù"));
    }
}
