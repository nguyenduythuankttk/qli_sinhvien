package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import csdl.CsdlThu;

class BaoNghiIT extends CsdlThu {
    @Test
    void chiGiangVienCuaLopXemDuocDon() {
        var service = new BaoNghiService();
        assertEquals(1, service.donCuaToi(3, 1).id());
        assertThrows(util.KhongTimThayException.class, () -> service.donCuaToi(4, 1));
        assertThrows(util.KhongCoQuyenException.class, () -> service.canDuyet(3));
    }
}
