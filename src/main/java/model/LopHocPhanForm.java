package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record LopHocPhanForm(String ma, String hocPhanId, String hocKyId, String giangVienId, String siSoToiDa) {
    public static LopHocPhanForm tu(HttpServletRequest req) {
        return new LopHocPhanForm(ThamSo.chuoi(req, "ma"), ThamSo.chuoi(req, "hocPhanId"),
                ThamSo.chuoi(req, "hocKyId"), ThamSo.chuoi(req, "giangVienId"), ThamSo.chuoi(req, "siSoToiDa"));
    }

    public static LopHocPhanForm tu(LopHocPhan lop) {
        return new LopHocPhanForm(lop.ma(), Long.toString(lop.hocPhanId()), Long.toString(lop.hocKyId()),
                Long.toString(lop.giangVienId()), Integer.toString(lop.siSoToiDa()));
    }

    public LopHocPhan duLieu() {
        KiemTra.dung(ma.matches("[A-Za-z0-9._-]{2,30}"), "Sai mã lớp");
        return new LopHocPhan(0, ma, KiemTra.luaChon(hocPhanId, "học phần"), null,
                KiemTra.luaChon(hocKyId, "học kỳ"), null, KiemTra.luaChon(giangVienId, "giảng viên"), null,
                KiemTra.so(siSoToiDa, "1", "2147483647", 0, "sĩ số").intValueExact(), false);
    }
}
