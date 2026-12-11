package util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QuyDoiDiemTest {

    @ParameterizedTest
    @CsvSource({"8.0,8.8,8.5", "8.0,8.7,8.4", "5.0,3.3,4.0", "0,0,0.0", "10,10,10.0", "7.5,7.5,7.5"})
    void tongBonMuoiSauMuoiLamTronMotSo(BigDecimal qt, BigDecimal thi, BigDecimal tong) {
        assertEquals(tong, QuyDoiDiem.tong(qt, thi));
    }

    @ParameterizedTest
    @CsvSource({"10.0,A,4,true", "8.5,A,4,true", "8.4,B,3,true", "7.0,B,3,true", "6.9,C,2,true", "5.5,C,2,true",
            "5.4,D,1,true", "4.0,D,1,true", "3.9,F,0,false", "0.0,F,0,false"})
    void quyDoiDungTungMoc(BigDecimal tong, String chu, int he4, boolean dat) {
        assertEquals(chu, QuyDoiDiem.chu(tong));
        assertEquals(he4, QuyDoiDiem.he4(tong));
        assertEquals(dat, QuyDoiDiem.dat(tong));
    }
}
