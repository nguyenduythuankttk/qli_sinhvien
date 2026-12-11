package util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class QuyDoiDiem {

    private static final BigDecimal HE_SO_QT = new BigDecimal("0.4");
    private static final BigDecimal HE_SO_THI = new BigDecimal("0.6");

    private enum Muc {
        A("8.5", 4), B("7.0", 3), C("5.5", 2), D("4.0", 1), F("0", 0);

        private final BigDecimal tu;
        private final int he4;

        Muc(String tu, int he4) {
            this.tu = new BigDecimal(tu);
            this.he4 = he4;
        }
    }

    private QuyDoiDiem() {
    }

    public static BigDecimal tong(BigDecimal qt, BigDecimal thi) {
        return qt.multiply(HE_SO_QT).add(thi.multiply(HE_SO_THI)).setScale(1, RoundingMode.HALF_UP);
    }

    public static String chu(BigDecimal tong) {
        return muc(tong).name();
    }

    public static int he4(BigDecimal tong) {
        return muc(tong).he4;
    }

    public static boolean dat(BigDecimal tong) {
        return muc(tong) != Muc.F;
    }

    private static Muc muc(BigDecimal tong) {
        for (Muc muc : Muc.values()) {
            if (tong.compareTo(muc.tu) >= 0) {
                return muc;
            }
        }
        return Muc.F;
    }
}
