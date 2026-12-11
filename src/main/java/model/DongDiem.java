package model;

import java.math.BigDecimal;

import util.QuyDoiDiem;

public record DongDiem(long dangKyId, String maSv, String hoTen, BigDecimal diemQt, BigDecimal diemThi) {

    public boolean du() {
        return diemQt != null && diemThi != null;
    }

    public BigDecimal tong() {
        return du() ? QuyDoiDiem.tong(diemQt, diemThi) : null;
    }
}
