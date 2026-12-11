package model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TietHocTest {
    @Test
    void tietChungTinhLaTrungLich() {
        assertTrue(new TietHoc(1, 3).trung(new TietHoc(3, 4)));
        assertTrue(new TietHoc(1, 5).trung(new TietHoc(2, 4)));
        assertFalse(new TietHoc(1, 3).trung(new TietHoc(4, 6)));
    }
}
