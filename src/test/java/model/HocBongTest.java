package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

class HocBongTest {

    private static final LocalDateTime HAN = LocalDateTime.of(2027, 1, 31, 23, 59, 59);
    private static final LocalDateTime TRUOC_HAN = LocalDateTime.of(2027, 1, 10, 8, 0);

    private final HocBong hocBong = new HocBong(1, "Khuyến khích", 1, "HK2", new BigDecimal("5000000"), 2,
            new BigDecimal("3.00"), 6, HAN, 0, 0);

    @Test
    void duDieuKienThiKhongCoLyDo() {
        assertEquals("", hocBong.lyDoKhongDuoc(TRUOC_HAN, true, List.of(mon(3, true, "7.0"), mon(3, true, "7.0"))));
    }

    @Test
    void tungLyDoKhongDuoc() {
        List<MonHoc> tot = List.of(mon(3, true, "9.0"), mon(3, true, "9.0"));

        assertEquals("Hết hạn", hocBong.lyDoKhongDuoc(HAN.plusSeconds(1), true, tot));
        assertEquals("Không đang học", hocBong.lyDoKhongDuoc(TRUOC_HAN, false, tot));
        assertEquals("Chưa đủ điểm", hocBong.lyDoKhongDuoc(TRUOC_HAN, true, List.of()));
        assertEquals("Chưa đủ điểm", hocBong.lyDoKhongDuoc(TRUOC_HAN, true,
                List.of(mon(3, true, "9.0"), mon(3, true, "9.0"), mon(3, false, "9.0"))));
        assertEquals("GPA chưa đủ", hocBong.lyDoKhongDuoc(TRUOC_HAN, true,
                List.of(mon(3, true, "6.9"), mon(3, true, "8.4"))));
        assertEquals("Thiếu tín chỉ", hocBong.lyDoKhongDuoc(TRUOC_HAN, true, List.of(mon(3, true, "9.0"))));
    }

    @Test
    void tienHienCoDauCham() {
        assertEquals("5.000.000 đ", hocBong.tienHien());
    }

    private static MonHoc mon(int tinChi, boolean daChot, String diem) {
        return new MonHoc("Môn", tinChi, daChot, new BigDecimal(diem), new BigDecimal(diem));
    }
}
