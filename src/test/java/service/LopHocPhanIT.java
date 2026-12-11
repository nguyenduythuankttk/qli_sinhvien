package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class LopHocPhanIT extends CsdlThu {
    @Test
    void xemLichVaChanXoaLichLopDaCoSinhVien() {
        var service = new LopHocPhanService();
        var cu = service.chiTiet(2, 5).lich();
        assertEquals(2, cu.size());
        assertNotEquals("Không có lỗi", loi(() -> service.xoaLich(2, 5, cu.get(0).id())));
        assertEquals(cu, service.chiTiet(2, 5).lich());
    }
}
