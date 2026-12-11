package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public record Gpa(BigDecimal he10, BigDecimal he4, int tinChi) {

    public static Optional<Gpa> tinh(List<MonHoc> mon) {
        BigDecimal tong10 = BigDecimal.ZERO;
        BigDecimal tong4 = BigDecimal.ZERO;
        int tinChi = 0;
        for (MonHoc m : mon) {
            if (m.daChot()) {
                tong10 = tong10.add(m.tong().multiply(BigDecimal.valueOf(m.soTinChi())));
                tong4 = tong4.add(BigDecimal.valueOf((long) m.he4() * m.soTinChi()));
                tinChi += m.soTinChi();
            }
        }
        return tinChi == 0 ? Optional.empty()
                : Optional.of(new Gpa(trungBinh(tong10, tinChi), trungBinh(tong4, tinChi), tinChi));
    }

    private static BigDecimal trungBinh(BigDecimal tong, int tinChi) {
        return tong.divide(BigDecimal.valueOf(tinChi), 2, RoundingMode.HALF_UP);
    }
}
