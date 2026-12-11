package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record HocPhanForm(String ma, String ten, String soTinChi, String khoaId, String hocPhanTruocId) {

    public static HocPhanForm tu(HttpServletRequest req) {
        return new HocPhanForm(ThamSo.chuoi(req, "ma"),
                ThamSo.chuoi(req, "ten"),
                ThamSo.chuoi(req, "soTinChi"),
                ThamSo.chuoi(req, "khoaId"),
                ThamSo.chuoi(req, "hocPhanTruocId"));
    }

    public static HocPhanForm tu(HocPhan dong) {
        return new HocPhanForm(dong.ma(),
                dong.ten(),
                String.valueOf(dong.soTinChi()),
                String.valueOf(dong.khoaId()),
                dong.hocPhanTruocId() == null ? "" : dong.hocPhanTruocId().toString());
    }

    public HocPhan duLieu() {
        HocPhan dong = new HocPhan(0, ma,
                ten,
                KiemTra.so(soTinChi, "1", "2147483647", 0, "tín chỉ").intValueExact(),
                KiemTra.luaChon(khoaId, "khoa"),
                hocPhanTruocId.isEmpty() ? null : KiemTra.luaChon(hocPhanTruocId, "học phần trước"));
        KiemTra.ma(ma, "mã học phần");
        KiemTra.batBuoc(ten, 100, "tên học phần");
        return dong;
    }
}
