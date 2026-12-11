package model;

import java.math.BigDecimal;

import util.KiemTra;

public record DiemForm(String qt, String thi) {

    public BigDecimal diemQt() {
        return so(qt);
    }

    public BigDecimal diemThi() {
        return so(thi);
    }

    private static BigDecimal so(String giaTri) {
        return giaTri.isBlank() ? null : KiemTra.so(giaTri, "0", "10", 1, "điểm");
    }
}
