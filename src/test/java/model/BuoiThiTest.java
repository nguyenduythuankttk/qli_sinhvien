package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BuoiThiTest {
    @Test
    void chiCanhBaoKhiVuotMotPhanNam() {
        assertFalse(buoi(3, 15).camThi());
        assertTrue(buoi(4, 15).camThi());
        assertFalse(buoi(0, 0).camThi());
    }

    private BuoiThi buoi(int vang, int tong) {
        return new BuoiThi(1, "CTDL", "Cấu trúc dữ liệu", null, null, null, null, vang, tong);
    }
}
