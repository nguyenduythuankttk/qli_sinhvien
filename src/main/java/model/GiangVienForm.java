package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record GiangVienForm(String maGv, String hoTen, String email, String khoaId, String matKhau) {

    public static GiangVienForm tu(HttpServletRequest req) {
        return new GiangVienForm(ThamSo.chuoi(req, "maGv"), ThamSo.chuoi(req, "hoTen"), ThamSo.chuoi(req, "email"),
                ThamSo.chuoi(req, "khoaId"), ThamSo.matKhau(req, "matKhau"));
    }

    public static GiangVienForm tu(GiangVien gv) {
        return new GiangVienForm(gv.maGv(), gv.hoTen(), gv.email(), String.valueOf(gv.khoaId()), "");
    }

    public void kiemTra() {
        KiemTra.ma(maGv, "mã");
        KiemTra.batBuoc(hoTen, 100, "họ tên");
        KiemTra.email(email);
        KiemTra.luaChon(khoaId, "khoa");
    }
}
