package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record PhongHocForm(String ma, String sucChua) {

    public static PhongHocForm tu(HttpServletRequest req) {
        return new PhongHocForm(ThamSo.chuoi(req, "ma"),
                ThamSo.chuoi(req, "sucChua"));
    }

    public static PhongHocForm tu(PhongHoc dong) {
        return new PhongHocForm(dong.ma(),
                String.valueOf(dong.sucChua()));
    }

    public PhongHoc duLieu() {
        PhongHoc dong = new PhongHoc(0, ma,
                KiemTra.so(sucChua, "1", "2147483647", 0, "sức chứa").intValueExact());
        KiemTra.ma(ma, "mã phòng");
        return dong;
    }
}
