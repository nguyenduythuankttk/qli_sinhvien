package model;

import java.math.BigDecimal;

import util.QuyDoiDiem;

public record MonHoc(String hocPhan, int soTinChi, boolean daChot, BigDecimal diemQt, BigDecimal diemThi) {

    public BigDecimal tong() {
        return daChot ? QuyDoiDiem.tong(diemQt, diemThi) : null;
    }

    public Integer he4() {
        return daChot ? QuyDoiDiem.he4(tong()) : null;
    }

    public String chu() {
        return daChot ? QuyDoiDiem.chu(tong()) : null;
    }
}
