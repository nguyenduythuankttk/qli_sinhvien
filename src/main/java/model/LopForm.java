package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record LopForm(String ma, String ten, String khoaId) {

    public static LopForm tu(HttpServletRequest req) {
        return new LopForm(ThamSo.chuoi(req, "ma"), ThamSo.chuoi(req, "ten"), ThamSo.chuoi(req, "khoaId"));
    }

    public static LopForm tu(Lop lop) {
        return new LopForm(lop.ma(), lop.ten(), String.valueOf(lop.khoaId()));
    }

    public void kiemTra() {
        KiemTra.ma(ma, "mã");
        KiemTra.batBuoc(ten, 100, "tên lớp");
        KiemTra.luaChon(khoaId, "khoa");
    }
}
