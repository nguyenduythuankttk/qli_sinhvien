package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record DayBuForm(String phongId, String ngay, String tietBatDau, String tietKetThuc) {
    public static DayBuForm tu(HttpServletRequest req) {
        return new DayBuForm(ThamSo.chuoi(req, "phongId"), ThamSo.chuoi(req, "ngay"),
                ThamSo.chuoi(req, "tietBatDau"), ThamSo.chuoi(req, "tietKetThuc"));
    }

    public BuoiDayBu duLieu() {
        return new BuoiDayBu(0, KiemTra.luaChon(phongId, "phòng"), null, KiemTra.ngay(ngay, "ngày bù"),
                TietHoc.tu(tietBatDau, tietKetThuc), TrangThaiDon.CHO_DUYET);
    }
}
