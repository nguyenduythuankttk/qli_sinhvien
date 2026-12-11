package model;

import jakarta.servlet.http.HttpServletRequest;
import util.ThamSo;

public record TaiKhoanForm(String tenDangNhap, String vaiTroId, String matKhau) {

    public static TaiKhoanForm tu(HttpServletRequest req) {
        return new TaiKhoanForm(ThamSo.chuoi(req, "tenDangNhap"), ThamSo.chuoi(req, "vaiTroId"),
                ThamSo.matKhau(req, "matKhau"));
    }
}
