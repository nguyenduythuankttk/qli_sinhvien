package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record LichHocForm(String phongId, String thu, String tietBatDau, String tietKetThuc) {
    public static LichHocForm tu(HttpServletRequest req) {
        return new LichHocForm(ThamSo.chuoi(req, "phongId"), ThamSo.chuoi(req, "thu"),
                ThamSo.chuoi(req, "tietBatDau"), ThamSo.chuoi(req, "tietKetThuc"));
    }

    public LichHoc duLieu() {
        return new LichHoc(0, KiemTra.luaChon(phongId, "phòng"), null,
                KiemTra.so(thu, "2", "8", 0, "thứ").intValueExact(), TietHoc.tu(tietBatDau, tietKetThuc));
    }
}
