package model;

import jakarta.servlet.http.HttpServletRequest;
import util.ThamSo;

public record BaoNghiForm(String ngay, String lyDo) {
    public static BaoNghiForm tu(HttpServletRequest req) {
        return new BaoNghiForm(ThamSo.chuoi(req, "ngay"), ThamSo.chuoi(req, "lyDo"));
    }
}
