package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record KhoaForm(String ma, String ten) {

    public static KhoaForm tu(HttpServletRequest req) {
        return new KhoaForm(ThamSo.chuoi(req, "ma"), ThamSo.chuoi(req, "ten"));
    }

    public static KhoaForm tu(Khoa khoa) {
        return new KhoaForm(khoa.ma(), khoa.ten());
    }

    public void kiemTra() {
        KiemTra.ma(ma, "mã");
        KiemTra.batBuoc(ten, 100, "tên khoa");
    }
}
