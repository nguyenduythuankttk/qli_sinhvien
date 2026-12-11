package model;

import util.KiemTra;

public record TietHoc(int batDau, int ketThuc) {
    public TietHoc {
        KiemTra.dung(batDau >= 1 && batDau <= ketThuc && ketThuc <= 12, "Sai khoảng tiết");
    }

    public static TietHoc tu(String tietBatDau, String tietKetThuc) {
        return new TietHoc(KiemTra.so(tietBatDau, "1", "12", 0, "tiết đầu").intValueExact(),
                KiemTra.so(tietKetThuc, "1", "12", 0, "tiết cuối").intValueExact());
    }

    public boolean trung(TietHoc tiet) {
        return batDau <= tiet.ketThuc && tiet.batDau <= ketThuc;
    }
}
