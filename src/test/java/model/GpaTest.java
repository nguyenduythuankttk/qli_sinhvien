package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class GpaTest {

    @Test
    void tinhTheoTinChiChoCaHaiThang() {
        Gpa gpa = Gpa.tinh(List.of(mon(3, true, "8.0", "8.7"), mon(3, true, "7.0", "7.5"), mon(2, true, "9.0", "9.0")))
                .orElseThrow();

        assertEquals(new BigDecimal("8.14"), gpa.he10());
        assertEquals(new BigDecimal("3.25"), gpa.he4());
        assertEquals(8, gpa.tinChi());
    }

    @Test
    void monTruotVanTinhVaoGpa() {
        Gpa gpa = Gpa.tinh(List.of(mon(3, true, "9.0", "9.0"), mon(3, true, "3.0", "3.0"))).orElseThrow();

        assertEquals(new BigDecimal("2.00"), gpa.he4());
    }

    @Test
    void lopChuaChotThiBoQua() {
        Gpa gpa = Gpa.tinh(List.of(mon(3, true, "9.0", "9.0"), mon(3, false, "1.0", "1.0"))).orElseThrow();

        assertEquals(new BigDecimal("4.00"), gpa.he4());
        assertTrue(Gpa.tinh(List.of(mon(3, false, "9.0", "9.0"))).isEmpty());
        assertTrue(Gpa.tinh(List.of()).isEmpty());
    }

    private static MonHoc mon(int tinChi, boolean daChot, String qt, String thi) {
        return new MonHoc("Môn", tinChi, daChot, new BigDecimal(qt), new BigDecimal(thi));
    }
}
