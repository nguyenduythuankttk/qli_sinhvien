package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import csdl.CsdlThu;
import dao.DiemDao;
import model.BangDiemHocKy;
import model.DiemForm;
import model.DongDiem;
import model.LopDay;
import util.Db;
import util.KhongCoQuyenException;
import util.KhongTimThayException;

class DiemIT extends CsdlThu {

    private static final long DAO_TAO = 2;
    private static final long GV01 = 3;
    private static final long GV02 = 4;
    private static final long SV01 = 7;
    private static final long SV06 = 12;
    private static final long LOP_DA_CHOT = 1;
    private static final long LOP_CUA_GV01 = 5;
    private static final long LOP_CUA_GV02 = 6;
    private static final long LOP_CHUA_MO = 9;

    private final DiemService service = new DiemService();

    @Test
    void giangVienChiThayLopMinhDaBatDau() {
        doiHocKy3VaoTuongLai();

        assertEquals(List.of(5L, 1L), service.lopDay(GV01).stream().map(LopDay::id).toList());
        assertEquals(6, service.lopDay(GV01).get(0).siSo());
    }

    @Test
    void khongMoDuocLopNguoiKhacHoacLopChuaBatDau() {
        doiHocKy3VaoTuongLai();

        assertThrows(KhongTimThayException.class, () -> service.bangDiemLop(GV01, LOP_CUA_GV02));
        assertThrows(KhongTimThayException.class, () -> service.bangDiemLop(GV01, LOP_CHUA_MO));
        assertThrows(KhongTimThayException.class, () -> service.chot(GV01, LOP_CUA_GV02));
        assertThrows(KhongCoQuyenException.class, () -> service.bangDiemLop(DAO_TAO, LOP_CUA_GV01));
    }

    @Test
    void luuDiemMoiVaSuaLai() {
        long dangKyId = dangKyId(1, LOP_CUA_GV01);

        service.luu(GV01, LOP_CUA_GV01, Map.of(dangKyId, new DiemForm("8", "")));
        assertEquals("8.0", giaTri("SELECT diem_qt FROM diem WHERE dang_ky_id = " + dangKyId));
        assertNull(giaTri("SELECT diem_thi FROM diem WHERE dang_ky_id = " + dangKyId));

        service.luu(GV01, LOP_CUA_GV01, Map.of(dangKyId, new DiemForm("8", "8,8")));
        DongDiem dong = service.bangDiemLop(GV01, LOP_CUA_GV01).dong().get(0);
        assertEquals(new BigDecimal("8.5"), dong.tong());
    }

    @Test
    void khongLuuDuocDiemChoDangKyCuaLopKhac() {
        long dangKyLopKhac = dangKyId(1, LOP_CUA_GV02);
        long dangKyLopMinh = dangKyId(1, LOP_CUA_GV01);
        Map<Long, DiemForm> diem = new LinkedHashMap<>();
        diem.put(dangKyLopMinh, new DiemForm("9", "9"));
        diem.put(dangKyLopKhac, new DiemForm("10", "10"));

        assertThrows(KhongTimThayException.class, () -> service.luu(GV01, LOP_CUA_GV01, diem));

        assertEquals("0", giaTri("SELECT COUNT(*) FROM diem WHERE dang_ky_id IN (" + dangKyLopKhac + ", " + dangKyLopMinh + ")"));
    }

    @Test
    void diemSaiThiKhongLuuGi() {
        long dangKyId = dangKyId(1, LOP_CUA_GV01);

        assertEquals("Sai điểm", loi(() -> service.luu(GV01, LOP_CUA_GV01, Map.of(dangKyId, new DiemForm("11", "5")))));
        assertEquals("0", giaTri("SELECT COUNT(*) FROM diem WHERE dang_ky_id = " + dangKyId));
    }

    @Test
    void chotXongThiKhongSuaDuoc() {
        assertEquals("Còn thiếu điểm", loi(() -> service.chot(GV01, LOP_CUA_GV01)));

        service.luu(GV01, LOP_CUA_GV01, diemCaLop(LOP_CUA_GV01, "7", "7"));
        service.chot(GV01, LOP_CUA_GV01);

        assertEquals("1", giaTri("SELECT da_chot_diem FROM lop_hoc_phan WHERE id = 5"));
        assertEquals("0", giaTri("SELECT da_chot_diem FROM lop_hoc_phan WHERE id = 6"));
        assertEquals("Đã chốt điểm", loi(() -> service.luu(GV01, LOP_CUA_GV01, diemCaLop(LOP_CUA_GV01, "9", "9"))));
        assertEquals("Đã chốt điểm", loi(() -> service.chot(GV01, LOP_DA_CHOT)));
    }

    @Test
    void sinhVienChiThayDiemMinhVaDiemDaChot() {
        List<BangDiemHocKy> bangDiem = service.bangDiem(SV01);
        BangDiemHocKy hk2 = bangDiem.get(bangDiem.size() - 1);

        assertEquals("HK2 2025-2026", hk2.hocKy());
        assertEquals(new BigDecimal("4.00"), hk2.gpa().he4());
        assertEquals(new BigDecimal("8.85"), hk2.gpa().he10());

        service.luu(GV01, LOP_CUA_GV01, diemCaLop(LOP_CUA_GV01, "7", "7"));
        BangDiemHocKy hk1 = service.bangDiem(SV01).get(0);
        assertNull(hk1.gpa());
        assertTrue(hk1.mon().stream().allMatch(m -> m.tong() == null));

        service.chot(GV01, LOP_CUA_GV01);
        assertEquals(new BigDecimal("3.00"), service.bangDiem(SV01).get(0).gpa().he4());
        assertThrows(KhongCoQuyenException.class, () -> service.bangDiem(GV02));
    }

    @Test
    void daDatHocPhanTruoc() {
        assertTrue(daDat(1, 1));
        assertFalse(daDat(6, 1));
        assertFalse(daDat(8, 1));
        assertEquals(new BigDecimal("3.0"), service.bangDiem(SV06).get(1).mon().get(0).tong());
    }

    private static boolean daDat(long sinhVienId, long hocPhanId) {
        return Db.doc(conn -> new DiemDao().daDat(conn, sinhVienId, hocPhanId));
    }

    private static long dangKyId(long sinhVienId, long lopHocPhanId) {
        return Long.parseLong(giaTri("SELECT id FROM dang_ky WHERE sinh_vien_id = " + sinhVienId
                + " AND lop_hoc_phan_id = " + lopHocPhanId));
    }

    private static Map<Long, DiemForm> diemCaLop(long lopHocPhanId, String qt, String thi) {
        Map<Long, DiemForm> diem = new LinkedHashMap<>();
        for (String id : giaTri("SELECT GROUP_CONCAT(id) FROM dang_ky WHERE lop_hoc_phan_id = " + lopHocPhanId).split(",")) {
            diem.put(Long.valueOf(id), new DiemForm(qt, thi));
        }
        return diem;
    }

    private static void doiHocKy3VaoTuongLai() {
        ghi("UPDATE hoc_ky SET ngay_bat_dau = CURDATE() + INTERVAL 30 DAY, ngay_ket_thuc = CURDATE() + INTERVAL 150 DAY WHERE id = 3");
    }
}
