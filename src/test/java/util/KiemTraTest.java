package util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class KiemTraTest {

    @Test
    void thieuGiaTriThiBaoTenTruong() {
        assertEquals("Thiếu họ tên", loi(() -> KiemTra.batBuoc("", 100, "họ tên")));
        assertEquals("Họ tên quá dài", loi(() -> KiemTra.batBuoc("a".repeat(101), 100, "họ tên")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "a b", "<b>", "mã", "123456789012345678901"})
    void maSaiThiChan(String ma) {
        assertThrows(NghiepVuException.class, () -> KiemTra.ma(ma, "mã"));
    }

    @Test
    void maDungThiQua() {
        assertDoesNotThrow(() -> KiemTra.ma("25CNTT-1", "mã"));
    }

    @Test
    void ngayPhaiCoThat() {
        assertEquals(LocalDate.of(2007, 2, 28), KiemTra.ngay("2007-02-28", "ngày sinh"));
        assertEquals("Sai ngày sinh", loi(() -> KiemTra.ngay("2007-02-30", "ngày sinh")));
    }

    @Test
    void soPhaiTrongKhoangVaDungSoLe() {
        assertEquals(new BigDecimal("8.5"), KiemTra.so("8,5", "0", "10", 1, "điểm"));
        assertEquals("Sai điểm", loi(() -> KiemTra.so("10.1", "0", "10", 1, "điểm")));
        assertEquals("Sai điểm", loi(() -> KiemTra.so("8.55", "0", "10", 1, "điểm")));
        assertEquals("Sai điểm", loi(() -> KiemTra.so("1e1", "0", "10", 1, "điểm")));
        assertEquals("Sai điểm", loi(() -> KiemTra.so("", "0", "10", 1, "điểm")));
    }

    @Test
    void matKhauTuSauKyTuDenBayMuoiHaiByte() {
        assertDoesNotThrow(() -> KiemTra.matKhau("abcdef"));
        assertEquals("Mật khẩu từ 6 ký tự", loi(() -> KiemTra.matKhau("abcde")));
        assertEquals("Mật khẩu quá dài", loi(() -> KiemTra.matKhau("ế".repeat(25))));
    }

    @Test
    void khacMotDongThiKhongTimThay() {
        assertDoesNotThrow(() -> KiemTra.motDong(1));
        assertThrows(KhongTimThayException.class, () -> KiemTra.motDong(0));
        assertThrows(KhongTimThayException.class, () -> KiemTra.motDong(2));
    }

    private static String loi(Runnable viec) {
        return assertThrows(NghiepVuException.class, viec::run).getMessage();
    }
}
